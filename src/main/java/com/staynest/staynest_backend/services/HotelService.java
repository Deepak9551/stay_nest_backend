package com.staynest.staynest_backend.services;


import com.staynest.staynest_backend.dto.BookingDto;
import com.staynest.staynest_backend.dto.HotelDto;
import com.staynest.staynest_backend.dto.HotelInfo;
import com.staynest.staynest_backend.dto.HotelReportDto;

import java.time.LocalDate;
import java.util.List;

public interface HotelService {

    HotelDto createNewHotel(HotelDto create_hotel_request);

    HotelDto getHotel(Long hotel_id);

    HotelDto update_hotel(Long hotel_id , HotelDto update_hotel_request);

    void delete_hotel(Long hotel_id);

    void active_hotel(Long hotel_id);

    HotelInfo get_hotel_info(Long hotel_id);

    List<HotelDto> get_all_hotels();

    List<BookingDto> get_all_booking_by_hotel_Id(Long id);

    HotelReportDto get_hotel_report(Long id, LocalDate startDate, LocalDate endDate);
}
