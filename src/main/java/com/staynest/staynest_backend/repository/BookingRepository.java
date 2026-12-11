package com.staynest.staynest_backend.repository;

import com.staynest.staynest_backend.entity.Booking;
import com.staynest.staynest_backend.entity.Hotel;
import com.staynest.staynest_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {
 // create , update , fetch , delete booking
 Optional<Booking> findByPaymentSessionId(String paymentSessionId);

 List<Booking> findByHotel(Hotel hotel);

 List<Booking> findByHotelAndCreatedAtBetween(Hotel hotel, LocalDateTime createdAtStart, LocalDateTime createdAtEnd);

 List<Booking> findByUser(User user);


}
