package com.staynest.staynest_backend.services;

import com.staynest.staynest_backend.dto.*;
import com.staynest.staynest_backend.entity.Inventory;
import com.staynest.staynest_backend.entity.Room;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface InventoryService {

    void initialize_rooms_for_a_year(Room room);

    void delete_inventories(Room room);

    Page<HotelPriceDto> search_hotels(HotelSearchRequest hotelSearchRequest);

    List<InventoryDto> get_all_inventory_by_room(Long room_id);

    void update_inventory(Long room_id, UpdateInventoryRequestDto updateInventoryRequestDto);
}
