package com.example.hotel.service;

import com.example.common.exception.AppException;
import com.example.hotel.dto.RoomDTO;
import com.example.hotel.entity.Hotel;
import com.example.hotel.entity.Room;
import com.example.hotel.mapper.RoomMapper;
import com.example.hotel.repository.RoomRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RoomService {

  private final RoomRepository roomRepository;
  private final HotelService hotelService;
  private final RoomMapper roomMapper;

  public List<RoomDTO> getAllAvailable(Long hotelId, LocalDate startDate, LocalDate endDate) {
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
      rooms = (hotelId != null)
          ? roomRepository.findByHotelIdAndAvailableTrue(hotelId)
          : roomRepository.findByAvailableTrue();
    }

    return rooms.stream()
        .map(roomMapper::toDto)
        .toList();
  }

  public RoomDTO create(RoomDTO dto) {
    Hotel hotel = hotelService.getByIdOrThrow(dto.getHotelId());
    Room room = roomMapper.toEntity(dto, hotel);
    room.setId(null);
    room.setAvailable(true); // трактуем как "номер включен/активен"
    room.setTimesBooked(0);
    return roomMapper.toDto(roomRepository.save(room));
  }

  public Room getByIdOrThrow(Long id) {
    return roomRepository.findById(id)
        .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND",
            "Room with id=" + id + " not found"));
  }

  public void save(Room room) {
    roomRepository.save(room);
  }
}
