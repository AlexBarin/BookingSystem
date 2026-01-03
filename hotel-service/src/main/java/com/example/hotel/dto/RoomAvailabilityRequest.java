package com.example.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class RoomAvailabilityRequest {

  /**
   * Корреляционный идентификатор саги (для идемпотентности).
   */
  @NotBlank
  private String requestId;

  @NotNull
  private LocalDate startDate;

  @NotNull
  private LocalDate endDate;
}
