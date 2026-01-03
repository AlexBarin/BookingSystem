package com.example.hotel.mapper;

import com.example.hotel.dto.RoomDTO;
import com.example.hotel.entity.Hotel;
import com.example.hotel.entity.Room;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RoomMapper {

  @Mapping(source = "hotel.id", target = "hotelId")
  RoomDTO toDto(Room entity);

  @Mapping(source = "hotelId", target = "hotel")
  Room toEntity(RoomDTO dto, @Context Hotel hotel);

  default Hotel map(Long hotelId) {
    if (hotelId == null) return null;
    Hotel h = new Hotel();
    h.setId(hotelId);
    return h;
  }
}
