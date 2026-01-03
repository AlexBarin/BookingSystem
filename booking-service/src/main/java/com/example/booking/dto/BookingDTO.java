package com.example.booking.dto;

import com.example.booking.entity.BookingStatus;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Data;

@Data
public class BookingDTO {

  private Long id;
  private Long userId;
  private Long roomId;
  private LocalDate startDate;
  private LocalDate endDate;
  private BookingStatus status;
  private Instant createdAt;
  private String requestId;
}
