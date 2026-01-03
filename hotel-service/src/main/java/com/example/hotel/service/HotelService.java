package com.example.hotel.service;

import com.example.common.exception.AppException;
import com.example.hotel.dto.HotelDTO;
import com.example.hotel.entity.Hotel;
import com.example.hotel.mapper.HotelMapper;
import com.example.hotel.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HotelService {

  private final HotelRepository hotelRepository;
  private final HotelMapper hotelMapper;

  public List<HotelDTO> getAll() {
    return hotelRepository.findAll().stream()
        .map(hotelMapper::toDto)
        .toList();
  }

  public HotelDTO create(HotelDTO dto) {
    Hotel entity = hotelMapper.toEntity(dto);
    entity.setId(null);
    return hotelMapper.toDto(hotelRepository.save(entity));
  }

  public Hotel getByIdOrThrow(Long id) {
    return hotelRepository.findById(id)
        .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "HOTEL_NOT_FOUND",
            "Hotel with id=" + id + " not found"));
  }
}
