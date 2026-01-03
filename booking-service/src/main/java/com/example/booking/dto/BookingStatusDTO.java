package com.example.booking.dto;

import com.example.booking.entity.BookingStatus;
import lombok.Data;

@Data
public class BookingStatusDTO {

  private Long bookingId;
  private BookingStatus status;
}
