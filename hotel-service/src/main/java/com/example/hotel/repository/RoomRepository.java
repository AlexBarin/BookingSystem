package com.example.hotel.repository;

import com.example.hotel.entity.Room;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {

  List<Room> findByAvailableTrue();

  List<Room> findByHotelIdAndAvailableTrue(Long hotelId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from Room r where r.id = :id")
  Optional<Room> findByIdForUpdate(@Param("id") Long id);

  @Query("""
      select r from Room r
      where r.available = true
        and (:hotelId is null or r.hotel.id = :hotelId)
        and not exists (
          select 1 from RoomReservation rr
          where rr.room = r
            and rr.status = com.example.hotel.entity.ReservationStatus.CONFIRMED
            and rr.startDate < :endDate
            and rr.endDate > :startDate
        )
      """)
  List<Room> findAvailableForDates(
      @Param("hotelId") Long hotelId,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);
}
