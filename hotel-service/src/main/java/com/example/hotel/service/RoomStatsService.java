package com.example.hotel.service;

import com.example.common.exception.AppException;
import com.example.hotel.dto.RoomStatsDTO;
import com.example.hotel.entity.ReservationStatus;
import com.example.hotel.entity.Room;
import com.example.hotel.entity.RoomReservation;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.repository.RoomReservationRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomStatsService {

  private final RoomRepository roomRepository;
  private final RoomReservationRepository reservationRepository;

  public List<RoomStatsDTO> getStats(Long hotelId, LocalDate from, LocalDate to) {
    if (hotelId == null) {
      throw new AppException(HttpStatus.BAD_REQUEST, "HOTEL_ID_REQUIRED", "hotelId is required");
    }
    if (from == null || to == null) {
      throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_DATES", "from and to are required");
    }
    if (!to.isAfter(from)) {
      throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_DATES", "to must be after from");
    }

    long totalDays = ChronoUnit.DAYS.between(from, to);

    List<Room> rooms = roomRepository.findByHotelIdAndAvailableTrue(hotelId);
    List<RoomReservation> reservations = reservationRepository.findForHotelOverlapping(
        hotelId, ReservationStatus.CONFIRMED, from, to);

    Map<Long, RoomStatsDTO> stats = new HashMap<>();
    for (Room room : rooms) {
      RoomStatsDTO dto = new RoomStatsDTO();
      dto.setRoomId(room.getId());
      dto.setRoomNumber(room.getNumber());
      dto.setTimesBooked(room.getTimesBooked());
      dto.setBookingsCount(0);
      dto.setOccupiedDays(0);
      dto.setOccupancyRate(0.0);
      stats.put(room.getId(), dto);
    }

    for (RoomReservation rr : reservations) {
      Long roomId = rr.getRoom().getId();
      RoomStatsDTO dto = stats.get(roomId);
      if (dto == null) {
        continue;
      }
      dto.setBookingsCount(dto.getBookingsCount() + 1);

      LocalDate overlapStart = rr.getStartDate().isAfter(from) ? rr.getStartDate() : from;
      LocalDate overlapEnd = rr.getEndDate().isBefore(to) ? rr.getEndDate() : to;

      long overlapDays = ChronoUnit.DAYS.between(overlapStart, overlapEnd);
      if (overlapDays > 0) {
        dto.setOccupiedDays(dto.getOccupiedDays() + overlapDays);
      }
    }

    for (RoomStatsDTO dto : stats.values()) {
      dto.setOccupancyRate(totalDays == 0 ? 0.0 : (double) dto.getOccupiedDays() / (double) totalDays);
    }

    return stats.values().stream()
        .sorted((a, b) -> Double.compare(b.getOccupancyRate(), a.getOccupancyRate()))
        .toList();
  }
}
