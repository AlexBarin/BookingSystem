package com.example.hotel.mapper;

import com.example.hotel.dto.HotelDTO;
import com.example.hotel.entity.Hotel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HotelMapper {

  HotelDTO toDto(Hotel entity);

  Hotel toEntity(HotelDTO dto);
}
