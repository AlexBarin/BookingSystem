package com.example.hotel.service;

import com.example.common.exception.AppException;
import com.example.hotel.dto.RoomAvailabilityRequest;
import com.example.hotel.entity.ReservationStatus;
import com.example.hotel.entity.Room;
import com.example.hotel.entity.RoomReservation;
import com.example.hotel.repository.RoomReservationRepository;
import com.example.hotel.repository.RoomRepository;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityService {

  private final RoomRepository roomRepository;
  private final RoomReservationRepository reservationRepository;

  /**
   * Даты трактуются как [startDate, endDate) (endDate = дата выезда).
   * Это позволяет бронированиям "стыковаться" без конфликта: A(10-12) и B(12-15) — допустимо.
   */
  public void confirmAvailability(Long roomId, RoomAvailabilityRequest request) {
    validateDates(request.getStartDate(), request.getEndDate());

    String requestId = request.getRequestId();

    Optional<RoomReservation> existing = reservationRepository.findByRequestId(requestId);
    if (existing.isPresent()) {
      RoomReservation rr = existing.get();
      if (!rr.getRoom().getId().equals(roomId)
          || !rr.getStartDate().equals(request.getStartDate())
          || !rr.getEndDate().equals(request.getEndDate())) {
        throw new AppException(HttpStatus.CONFLICT, "REQUEST_ID_MISMATCH",
            "requestId already used with different reservation parameters");
      }
      if (rr.getStatus() == ReservationStatus.CANCELLED) {
        throw new AppException(HttpStatus.CONFLICT, "RESERVATION_CANCELLED",
            "Reservation for requestId=" + requestId + " was cancelled");
      }

      log.info("Idempotent confirm-availability: roomId={}, requestId={}", roomId, requestId);
      return;
    }

    // Lock the room row to prevent race conditions on parallel confirmations for the same room.
    Room room = roomRepository.findByIdForUpdate(roomId)
        .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND",
            "Room with id=" + roomId + " not found"));

    if (!room.isAvailable()) {
      throw new AppException(HttpStatus.CONFLICT, "ROOM_DISABLED",
          "Room " + roomId + " is disabled");
    }

    boolean overlapping = reservationRepository.existsOverlapping(
        roomId, ReservationStatus.CONFIRMED, request.getStartDate(), request.getEndDate());

    if (overlapping) {
      throw new AppException(HttpStatus.CONFLICT, "ROOM_NOT_AVAILABLE",
          "Room " + roomId + " is not available for the selected dates");
    }

    RoomReservation reservation = RoomReservation.builder()
        .room(room)
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .status(ReservationStatus.CONFIRMED)
        .requestId(requestId)
        .build();

    reservationRepository.save(reservation);
    room.setTimesBooked(room.getTimesBooked() + 1);
    roomRepository.save(room);

    log.info("Room reserved: roomId={}, requestId={}, start={}, end={}",
        roomId, requestId, request.getStartDate(), request.getEndDate());
  }

  public void release(Long roomId, RoomAvailabilityRequest request) {
    String requestId = request.getRequestId();

    Optional<RoomReservation> existing = reservationRepository.findByRequestId(requestId);
    if (existing.isEmpty()) {
      log.info("Idempotent release: reservation not found. roomId={}, requestId={}", roomId, requestId);
      return;
    }

    RoomReservation rr = existing.get();
    if (!rr.getRoom().getId().equals(roomId)) {
      log.info("Release ignored (roomId mismatch). requestId={}, expectedRoomId={}, actualRoomId={}",
          requestId, rr.getRoom().getId(), roomId);
      return;
    }

    if (rr.getStatus() == ReservationStatus.CANCELLED) {
      log.info("Idempotent release: already CANCELLED. roomId={}, requestId={}", roomId, requestId);
      return;
    }

    rr.setStatus(ReservationStatus.CANCELLED);
    reservationRepository.save(rr);

    log.info("Reservation cancelled: roomId={}, requestId={}", roomId, requestId);
  }

  private void validateDates(LocalDate start, LocalDate end) {
    if (start == null || end == null) {
      throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_DATES", "startDate and endDate are required");
    }
    if (!end.isAfter(start)) {
      throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_DATES", "endDate must be after startDate");
    }
  }
}
