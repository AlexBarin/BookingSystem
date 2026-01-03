package com.example.booking.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CreateBookingRequest {

  @NotNull(message = "roomId is required")
  private Long roomId;

  @NotNull(message = "startDate is required")
  @FutureOrPresent(message = "startDate must be today or in the future")
  private LocalDate startDate;

  @NotNull(message = "endDate is required")
  @FutureOrPresent(message = "endDate must be today or in the future")
  private LocalDate endDate;
}
