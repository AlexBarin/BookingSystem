package com.example.hotel.service;

import com.example.common.exception.AppException;
import com.example.hotel.dto.RecommendedRoomDTO;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.RoomRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecommendationService {

  private final RoomRepository roomRepository;

  public List<RecommendedRoomDTO> recommend(Long hotelId, LocalDate startDate, LocalDate endDate) {

    List<Room> rooms;
    if (startDate != null || endDate != null) {
      if (startDate == null || endDate == null) {
        throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_DATES",
            "Both startDate and endDate must be provided");
      }
      if (!endDate.isAfter(startDate)) {
        throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_DATES",
            "endDate must be after startDate");
      }
      rooms = roomRepository.findAvailableForDates(hotelId, startDate, endDate);
    } else {
      rooms = (hotelId == null)
          ? roomRepository.findByAvailableTrue()
          : roomRepository.findByHotelIdAndAvailableTrue(hotelId);
    }

    return rooms.stream()
        // Минимальная гарантия "равномерности" — берем менее забронированные номера раньше.
        .sorted(Comparator
            .comparingLong(Room::getTimesBooked)
            .thenComparingLong(Room::getId))
        .map(room -> {
          RecommendedRoomDTO dto = new RecommendedRoomDTO();
          dto.setRoomId(room.getId());
          dto.setHotelId(room.getHotel().getId());
          dto.setHotelName(room.getHotel().getName());
          dto.setRoomNumber(room.getNumber());
          dto.setTimesBooked(room.getTimesBooked());
          return dto;
        })
        .toList();
  }
}
