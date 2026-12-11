package com.staynest.staynest_backend.repository;

import com.staynest.staynest_backend.entity.Hotel;
import com.staynest.staynest_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HotelRepository extends JpaRepository<Hotel,Long> {
    List<Hotel> findByOwner(User owner);

    // Add , update , fetch , delete hotel

}
