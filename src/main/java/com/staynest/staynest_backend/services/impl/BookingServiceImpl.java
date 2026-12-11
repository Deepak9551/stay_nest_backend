package com.staynest.staynest_backend.services.impl;

import com.staynest.staynest_backend.dto.BookingDto;
import com.staynest.staynest_backend.dto.BookingRequest;
import com.staynest.staynest_backend.dto.GuestDto;
import com.staynest.staynest_backend.entity.*;
import com.staynest.staynest_backend.entity.enums.BookingStatus;
import com.staynest.staynest_backend.exception.ResourceNotFound;
import com.staynest.staynest_backend.exception.UnAuthorizedException;
import com.staynest.staynest_backend.mapper.BookingMapper;
import com.staynest.staynest_backend.mapper.GuestMapper;
import com.staynest.staynest_backend.repository.*;
import com.staynest.staynest_backend.services.BookingService;
import com.staynest.staynest_backend.services.CheckOutService;
import com.staynest.staynest_backend.strategy.PricingService;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.staynest.staynest_backend.advice.ErrorCode.*;
import static com.staynest.staynest_backend.utils.AppUtils.get_current_user;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {
    private final GuestRepository guestRepository;

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final GuestMapper guestMapper;
    private final CheckOutService checkOutService;
    private final PricingService pricingService;

    @Value("${frontend.success_url}")
    private  String FRONTEND_SUCCESS_URL;
    @Value("${frontend.failure_url}")
    private  String FRONTEND_FAILURE_URL;

    @Override
    @Transactional
    public BookingDto initialize_booking(BookingRequest bookingRequest) {

        log.info("Initialising booking for hostel : {} , room: {} , date {} - {}",
                bookingRequest.hotelId(),bookingRequest.roomId(),bookingRequest.checkInDate(),bookingRequest.checkOutDate());
        var hotel =  hotelRepository.findById(bookingRequest.hotelId())
                .orElseThrow(()-> new ResourceNotFound("hotel","hotel_id", HOTEL_NOT_FOUND));

        var room = roomRepository.findById(bookingRequest.roomId())
                .orElseThrow(() -> new ResourceNotFound("room", "room_Id", ROOM_NOT_FOUND));

        var date_count = ChronoUnit.DAYS.between(bookingRequest.checkInDate(), bookingRequest.checkOutDate())+1;

        List<Inventory> inventoryList = inventoryRepository.find_and_lock_available_inventory(room.getId(),hotel.getCity(), bookingRequest.checkInDate(), bookingRequest.checkOutDate(), bookingRequest.roomsCount());

        System.out.println(date_count);
        System.out.println(inventoryList.size());
        if(inventoryList.size()<date_count){
            throw new IllegalArgumentException("room not available");
        }

        // update the booked count in inventory

        // old way
//        for(Inventory inventory : inventoryList){
//            inventory.setReversedCount(inventory.getReversedCount() + bookingRequest.roomsCount());
//        }
//        inventoryRepository.saveAll(inventoryList);

        // reserved booing count and update booking count
        inventoryRepository.init_booking(room.getId(),hotel.getCity(), bookingRequest.checkInDate(),bookingRequest.checkOutDate(),bookingRequest.roomsCount());





        // DYNAMIC RESPONSE

        BigDecimal price_for_one_room = pricingService.calculate_total_price(inventoryList);

        BigDecimal total_price = price_for_one_room.multiply(BigDecimal.valueOf(bookingRequest.roomsCount()));

        // create booking
        Booking booking = Booking.builder()
                .hotel(hotel)
                .room(room)
                .roomCount(bookingRequest.roomsCount())
                .checkInDate(bookingRequest.checkInDate())
                .checkOutDate(bookingRequest.checkOutDate())
                .status(BookingStatus.RESERVED)
                .user(get_current_user())
                .amount(total_price)
                .build();
     booking =   bookingRepository.save(booking);

        return bookingMapper.toDto(booking);
    }

    @Override
    @Transactional
    public BookingDto add_guest(Long booking_id, List<GuestDto> guestDtoList) {

        log.info("Adding guest to the booking with ID: "+booking_id);
        Booking booking = bookingRepository.findById(booking_id)
                .orElseThrow(() -> new ResourceNotFound("booking", "booking", BOOKING_NOT_FOUND));

        User user = get_current_user();
        if(!booking.getUser().equals(user)){
            throw new UnAuthorizedException("User is not the belong to this booking",UNAUTHORIZED_BOOKING);
        }
        if(is_booking_expired(booking)){
            throw new  IllegalStateException("Booking has been expired");
        }
        if(booking.getStatus() != BookingStatus.RESERVED){
            throw new  IllegalStateException("Booking is not under RESERVED state  , so no guest are add");

        }
        for(GuestDto guestDto : guestDtoList){
            guestDto.setUser(get_current_user());
            Guest guest = guestMapper.toEntity(guestDto);

            log.info("guest: {} add to DB ",guestDto.getName());
            guestRepository.save(guest);

            booking.getGuests().add(guest);
            log.info("guest with name {} has been added to the booking with Id {}: ",guestDto.getName(),booking_id);
        }
        booking = bookingRepository.save(booking);

        return bookingMapper.toDto(booking);
    }

    @Override
    @Transactional
    public Map<String, String> initiate_payment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFound("booking", "booking", BOOKING_NOT_FOUND));

        if(!booking.getUser().equals(get_current_user())){
            throw new UnAuthorizedException("User is not the belong to this booking",UNAUTHORIZED_BOOKING);
        }
        if(is_booking_expired(booking)){
            throw new IllegalStateException("Booking has been expired");
        }
        if(booking.getStatus() != BookingStatus.RESERVED){
            throw new  IllegalStateException("Booking is not under RESERVED state  , so no guest are add");
        }
        if(booking.getGuests().isEmpty()){
            throw new  IllegalStateException("Booking has no guest");
        }
        String session_url = checkOutService.getCheckOutSession(booking,FRONTEND_SUCCESS_URL,FRONTEND_FAILURE_URL);

        booking.setStatus(BookingStatus.PENDING);
        return Map.of("sessionUrl",session_url);
    }

    @Override
    @Transactional
    public void capture_payment(Event event) {

        if(event.getType().equals("checkout.session.completed")){
        Session session =(Session) event.getDataObjectDeserializer().getObject().orElse(null);
        if(session == null) return;
        String sessionId = session.getId();


        log.info("Checkout Session ID received: {}", sessionId);
        // find the booking related to this session
        Booking booking = bookingRepository.findByPaymentSessionId(sessionId).orElseThrow(()->
            new ResourceNotFound("Session",session.getId(),SESSION_ID_NOT_FOUND));

        booking.setStatus(BookingStatus.CONFIRMED);

        // put lock on selective
        inventoryRepository.find_and_lock_reserved_inventory(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(),booking.getRoomCount());

        // update the room count of locked rows
        inventoryRepository.confirmBooking(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(),booking.getRoomCount());
        log.info("booking has been successfully confirmed with booking Id : {}",booking.getId());
        }
        else{
            log.info("Unhandle Event TYpe : {}",event.getType());
        }
    }

    @Transactional
    @Override
    public void cancel_booking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFound("booking", "booking", BOOKING_NOT_FOUND));

        User currentUser = get_current_user();

        if(!booking.getUser().equals(currentUser)){
            throw new UnAuthorizedException("User is not the belong to this booking",UNAUTHORIZED_BOOKING);
        }
        if(is_booking_expired(booking)){
            throw new IllegalStateException("Booking has been expired");
        }
        if(booking.getStatus() != BookingStatus.CONFIRMED){
            throw new  IllegalStateException("Booking is not under CONFIRMED state  , so no guest are add");
        }

        inventoryRepository.find_and_lock_reserved_inventory(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(),booking.getRoomCount());

        inventoryRepository.cancel_booking(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(),booking.getRoomCount());

        // refund payment ( by sessionId)
        try {
            Session session = Session.retrieve(booking.getPaymentSessionId());

            RefundCreateParams refundCreateParams = RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build();

            Refund.create(refundCreateParams); // this will invoke the refund
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<String, String> get_booking_status(Long bookingId) {

    Booking booking = bookingRepository.findById(bookingId)
               .orElseThrow(() -> new ResourceNotFound("booking", "booking", BOOKING_NOT_FOUND));

    return Map.of("status",booking.getStatus().toString());
    }

    @Override
    public List<Booking> get_all_hotel_booking(Hotel hotel) {
       return bookingRepository.findByHotel(hotel);
    }

    @Override
    public List<Booking> get_all_hotel_booking_In_Between_Date(Hotel hotel, LocalDateTime startDate, LocalDateTime endDate) {
        return bookingRepository.findByHotelAndCreatedAtBetween(hotel,startDate,endDate);
    }

    @Override
    public List<BookingDto> get_all_user_booking() {
        User user = get_current_user();
        List<Booking> users_booking = bookingRepository.findByUser(user);
        return bookingMapper.toDtos(users_booking);
    }

    @Override
    public BookingDto get_booking_by_payment_session_id(String paymentSessionId) {
        Booking booking = bookingRepository.findByPaymentSessionId(paymentSessionId).orElseThrow(() ->
                new ResourceNotFound("Session", paymentSessionId, SESSION_ID_NOT_FOUND));

        return bookingMapper.toDto(booking);
    }

    // Helper Methods
    // check booking is expired or not
    private boolean is_booking_expired(Booking booking){

        LocalDateTime expiration_time = booking.getCreatedAt().plusMinutes(10);
    return LocalDateTime.now().isAfter(expiration_time);
    }


}

