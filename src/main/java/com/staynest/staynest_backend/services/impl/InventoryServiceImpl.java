package com.staynest.staynest_backend.services.impl;

import com.staynest.staynest_backend.dto.*;
import com.staynest.staynest_backend.entity.Hotel;
import com.staynest.staynest_backend.entity.Inventory;
import com.staynest.staynest_backend.entity.Room;
import com.staynest.staynest_backend.exception.ResourceNotFound;
import com.staynest.staynest_backend.exception.UnAuthorizedException;
import com.staynest.staynest_backend.mapper.HotelMapper;
import com.staynest.staynest_backend.mapper.InventoryMapper;
import com.staynest.staynest_backend.repository.HotelMinPriceRepository;
import com.staynest.staynest_backend.repository.InventoryRepository;
import com.staynest.staynest_backend.repository.RoomRepository;
import com.staynest.staynest_backend.services.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.staynest.staynest_backend.advice.ErrorCode.ROOM_NOT_FOUND;
import static com.staynest.staynest_backend.advice.ErrorCode.UNAUTHORIZED;
import static com.staynest.staynest_backend.utils.AppUtils.get_current_user;

@Slf4j
@Service
@RequiredArgsConstructor

public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    private final HotelMapper hotelMapper;

    private final HotelMinPriceRepository hotelMinPriceRepository;

    private final RoomRepository roomRepository;

    private final InventoryMapper inventoryMapper;

    @Override
    public void initialize_rooms_for_a_year(Room room) {

        var today = LocalDate.now(); // Day 1
        var end_date = today.plusYears(1); // Day 1 + Day 356

        for (; !today.isAfter(end_date) ;today= today.plusDays(1)) {

            Inventory inventory = Inventory.builder()
                    .room(room)
                    .hotel(room.getHotel())
                    .date(today)
                    .city(room.getHotel().getCity())
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(room.getTotalCount())
                    .price(room.getBasePrice())
                    .bookedCount(0)
                    .reversedCount(0)
                    .closed(false)
                    .build();
            inventoryRepository.save(inventory);


        }

    }

    public void delete_inventories(Room room){
//        LocalDate today = LocalDate.now();
        inventoryRepository.deleteByRoom(room);
    }

    @Override
    public Page<HotelPriceDto> search_hotels(HotelSearchRequest hotelSearchRequest) {
        PageRequest pageRequest = PageRequest.of(hotelSearchRequest.page(),hotelSearchRequest.size());
        long dateCount = ChronoUnit.DAYS.between(hotelSearchRequest.startDate(), hotelSearchRequest.endDate()) + 1;
        Page<Hotel> hotelPage = inventoryRepository.find_hotel_in_inventory(hotelSearchRequest.city(), hotelSearchRequest.startDate(), hotelSearchRequest.endDate(), hotelSearchRequest.roomsCount(), dateCount, pageRequest);

        // business logic - 90 days
        Page<HotelPriceDto> page = hotelMinPriceRepository.find_hotels_with_available_inventory(
                hotelSearchRequest.city(),
                hotelSearchRequest.startDate(),
                hotelSearchRequest.endDate(),
                hotelSearchRequest.roomsCount(),
                dateCount,
                pageRequest
        );
        return page;

    }

    @Override
    public List<InventoryDto> get_all_inventory_by_room(Long room_id) {

        log.info("Getting All Inventory of rooms");
        Room room = roomRepository.findById(room_id)
                .orElseThrow(() -> new ResourceNotFound("room", "room_Id", ROOM_NOT_FOUND));
        if(!room.getHotel().getOwner().equals(get_current_user())){
            throw new UnAuthorizedException("hotel not belong to user :"+get_current_user().getUsername() , UNAUTHORIZED);
        }
        List<Inventory> inventories = inventoryRepository.findByRoomOrderByDate(room);

        return inventoryMapper.toDtos(inventories);

    }

    @Override
    @Transactional
    public void update_inventory(Long room_id, UpdateInventoryRequestDto updateInventoryRequestDto) {

        log.info("Trying to update the inventory for Room With Id :{}",room_id);

        // Before update Lock the inventory
        inventoryRepository.find_and_lock_inventory_for_update(room_id, updateInventoryRequestDto.surgeFactor(), updateInventoryRequestDto.startDate(),updateInventoryRequestDto.endDate());

        // update the inventory for that room Id ( update => surge factor, closed )
        inventoryRepository.updateInventory(room_id,updateInventoryRequestDto.closed(), updateInventoryRequestDto.surgeFactor(), updateInventoryRequestDto.startDate(),updateInventoryRequestDto.endDate());
    }
}
