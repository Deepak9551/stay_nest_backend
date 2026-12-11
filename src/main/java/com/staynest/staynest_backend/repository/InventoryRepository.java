package com.staynest.staynest_backend.repository;

import com.staynest.staynest_backend.entity.Hotel;
import com.staynest.staynest_backend.entity.Inventory;
import com.staynest.staynest_backend.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {

    @Modifying
    long deleteByRoomAndDateAfter(Room room, LocalDate date);

    @Modifying
    long deleteByRoom(Room room);

    //1.) fetch hotel from Inverntory which has some room
    // check hotel - room is available for particular days from start to end

    // example want 2 rooms
    // hotel - room ( group )
    // resultant table
    // hotel1 - room101 = 5 room
    // hotel1 - room102 = 4 room
    // hotel2 - room102  = 2 room

    // distinct hotel => hotel1

    @Query(
            """
      SELECT DISTINCT i.hotel
      FROM Inventory i
      WHERE i.city = :city
        AND i.date BETWEEN :startDate AND :endDate
        AND i.closed = false
        AND (i.totalCount - i.bookedCount - i.reversedCount) >= :roomsCount
      GROUP BY i.hotel, i.room
      HAVING COUNT(i.date) = :dateCount
"""
    )
    Page<Hotel> find_hotel_in_inventory(
            @Param("city") String city,
            @Param("startDate") LocalDate start_date,
            @Param("endDate") LocalDate end_date,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount ,
            Pageable pageable
    );

    @Modifying
    @Query("""
        update Inventory i
        set i.reversedCount = i.reversedCount + :roomsCount
        WHERE i.room.id = :roomId
        AND i.date BETWEEN :startDate AND :endDate
        AND i.closed = false
        AND (i.totalCount - i.bookedCount - i.reversedCount) >= :roomsCount
""")
    void init_booking(      @Param("roomId") Long roomId,
                       @Param("city") String city,
                       @Param("startDate") LocalDate start_date,
                       @Param("endDate") LocalDate end_date,
                       @Param("roomsCount") Integer roomsCount);

    // 2.) inventory for n days in which particular rooms are available
    @Query("""
        select i    FROM Inventory i
        WHERE i.city = :city
        AND i.room.id = :roomId
        AND i.date BETWEEN :startDate AND :endDate
        AND i.closed = false
        AND (i.totalCount - i.bookedCount - i.reversedCount) >= :roomsCount
""")
    @Lock(LockModeType.PESSIMISTIC_WRITE) // write lock ( put lock on selective rows )
    List<Inventory> find_and_lock_available_inventory(
            @Param("roomId") Long roomId,
            @Param("city") String city,
            @Param("startDate") LocalDate start_date,
            @Param("endDate") LocalDate end_date,
            @Param("roomsCount") Integer roomsCount
    );

    // 3.) fetch hotel from inventory between start or end date
    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate dateStart, LocalDate dateEnd);


    @Query(
            """
        select i    FROM Inventory i
        WHERE i.room.id = :roomId
        AND i.date BETWEEN :startDate AND :endDate
        AND i.closed = false
        AND (i.totalCount - i.bookedCount - i.reversedCount) >= :roomsCount
"""
    )
    @Lock(LockModeType.PESSIMISTIC_WRITE) // write lock ( put lock on selective rows )
    List<Inventory> find_and_lock_reserved_inventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate start_date,
            @Param("endDate") LocalDate end_date,
            @Param("roomsCount") Integer roomsCount
    );

    @Modifying
    @Query(
            """
        update  Inventory i
        set i.reversedCount = i.reversedCount - :roomsCount,
            i.bookedCount = i.bookedCount + :roomsCount
        WHERE i.room.id = :roomId
        AND i.date BETWEEN :startDate AND :endDate
        AND i.closed = false
        AND (i.totalCount - i.bookedCount - i.reversedCount) >= :roomsCount
"""
    )
    void confirmBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate start_date,
            @Param("endDate") LocalDate end_date,
            @Param("roomsCount") Integer roomsCount
    );

    @Modifying
    @Query(
            """
        update  Inventory i
        set
            i.bookedCount = i.bookedCount - :roomsCount
        WHERE i.room.id = :roomId
        AND i.date BETWEEN :startDate AND :endDate
        AND i.closed = false
        AND (i.totalCount - i.bookedCount ) >= :roomsCount
"""
    )
    void cancel_booking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate start_date,
            @Param("endDate") LocalDate end_date,
            @Param("roomsCount") Integer roomsCount
    );

    List<Inventory> findByRoomOrderByDate(Room room);


    // Update inventory for Room

    @Modifying
    @Query(
            """ 
         update Inventory i
         set i.surgeFactor = :surgeFactor,
          i.closed = :closed
         where i.room.id = :roomId
         AND   i.date BETWEEN :startDate AND :endDate
         """
    )
    void updateInventory(@Param("roomId") Long roomId,
                         @Param("closed") Boolean closed,
                         @Param("surgeFactor") BigDecimal surgeFactor,
                         @Param("startDate") LocalDate start_date,
                         @Param("endDate") LocalDate end_date);


    @Query(
            """ 
         select i FROM Inventory i
         where i.room.id = :roomId
         AND   i.surgeFactor = :surgeFactor
         AND   i.date BETWEEN :startDate AND :endDate
         """
    )
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> find_and_lock_inventory_for_update(@Param("roomId") Long roomId,

                         @Param("surgeFactor") BigDecimal surgeFactor,
                         @Param("startDate") LocalDate start_date,
                         @Param("endDate") LocalDate end_date);
}
