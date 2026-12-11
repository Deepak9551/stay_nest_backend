package com.staynest.staynest_backend.controller.admin;

import com.staynest.staynest_backend.dto.BookingDto;
import com.staynest.staynest_backend.dto.HotelDto;
import com.staynest.staynest_backend.dto.HotelReportDto;
import com.staynest.staynest_backend.entity.User;
import com.staynest.staynest_backend.services.HotelService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/hotels")
@Validated
public class HotelController {

    private final HotelService hotelService;


    @PostMapping
    public ResponseEntity<HotelDto> create_hotel(@Valid @RequestBody HotelDto hotelDto){
        hotelDto = hotelService.createNewHotel(hotelDto);
       return ResponseEntity.status(HttpStatus.CREATED).body(hotelDto);
    }
    @GetMapping("/{id}")
    public ResponseEntity<HotelDto> get_hotel(@PathVariable(value = "id")  @Positive(message = "Hotel ID must be greater than 0") Long hotel_id){
        HotelDto hotelDto = hotelService.getHotel(hotel_id);
        return ResponseEntity.status(HttpStatus.CREATED).body(hotelDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HotelDto> update_hotel(@PathVariable(value = "id")  @Positive(message = "Hotel ID must be greater than 0") Long hotel_id , @RequestBody HotelDto update_hotel_request){
        HotelDto hotelDto = hotelService.update_hotel(hotel_id, update_hotel_request);

        return ResponseEntity.ok(hotelDto);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete_hotel(@PathVariable(value = "id") Long hotel_id ){
        hotelService.delete_hotel(hotel_id);

        return ResponseEntity.noContent().build();
    }

    // Path= update a single or few field
    @PatchMapping("/{id}")
    public ResponseEntity<Void> active_hotel(@PathVariable(value = "id") Long hotel_id ){
        hotelService.active_hotel(hotel_id);

        return ResponseEntity.noContent().build();
    }

    // show Owner Hotels Only
    @GetMapping
    public ResponseEntity<List<HotelDto>> get_all_hotels(){

        return ResponseEntity.ok(hotelService.get_all_hotels());


    }

    // get all owner booking of a hotel
    @GetMapping("/{id}/booking")
    public ResponseEntity<List<BookingDto>> get_all_booking_by_hotel_Id(@PathVariable Long id){
       return ResponseEntity.ok( hotelService.get_all_booking_by_hotel_Id(id));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<HotelReportDto> get_hotel_report(@PathVariable Long id, @RequestParam(required = false) LocalDate start_date , @RequestParam(required = false) LocalDate end_date){
       if(start_date == null) start_date = LocalDate.now().minusMonths(1); // give revenue of 1 month
       if(end_date == null)  end_date = LocalDate.now();
       return ResponseEntity.ok(hotelService.get_hotel_report(id,start_date,end_date));
    }

}
