package com.example.hotel.repository;

import com.example.hotel.entity.ReservationStatus;
import com.example.hotel.entity.RoomReservation;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomReservationRepository extends JpaRepository<RoomReservation, Long> {

  Optional<RoomReservation> findByRequestId(String requestId);

  @Query("""
      select (count(rr) > 0) from RoomReservation rr
      where rr.room.id = :roomId
        and rr.status = :status
        and rr.startDate < :endDate
        and rr.endDate > :startDate
      """)
  boolean existsOverlapping(
      @Param("roomId") Long roomId,
      @Param("status") ReservationStatus status,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);

  @Query("""
      select rr from RoomReservation rr
      join fetch rr.room r
      join fetch r.hotel h
      where h.id = :hotelId
        and rr.status = :status
        and rr.startDate < :to
        and rr.endDate > :from
      """)
  List<RoomReservation> findForHotelOverlapping(
      @Param("hotelId") Long hotelId,
      @Param("status") ReservationStatus status,
      @Param("from") LocalDate from,
      @Param("to") LocalDate to);
}
