package com.staynest.staynest_backend.services;

import com.staynest.staynest_backend.dto.BookingDto;
import com.staynest.staynest_backend.dto.BookingRequest;
import com.staynest.staynest_backend.dto.GuestDto;
import com.staynest.staynest_backend.entity.Booking;
import com.staynest.staynest_backend.entity.Hotel;
import com.staynest.staynest_backend.entity.User;
import com.stripe.model.Event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface BookingService {

    BookingDto initialize_booking(BookingRequest bookingRequest);

    BookingDto add_guest( Long booking_id,List<GuestDto> guestDtoList);

    Map<String, String> initiate_payment(Long bookingId);

    void capture_payment(Event event);

    void cancel_booking(Long bookingId);

    Map<String,String> get_booking_status(Long bookingId);

    List<Booking> get_all_hotel_booking(Hotel hotel);

    List<Booking> get_all_hotel_booking_In_Between_Date(Hotel hotel, LocalDateTime startDate ,LocalDateTime endDate);

    List<BookingDto> get_all_user_booking();

    BookingDto get_booking_by_payment_session_id(String paymentSessionId);
}
