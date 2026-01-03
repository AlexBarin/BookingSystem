package com.example.booking.mapper;

import com.example.booking.dto.BookingDTO;
import com.example.booking.entity.Booking;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookingMapper {

  BookingDTO toDto(Booking booking);

  List<BookingDTO> toDtoList(List<Booking> bookings);
}
