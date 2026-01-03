package com.example.booking.service.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomAvailabilityRequest {

  @NotBlank
  private String requestId;

  @NotNull
  private LocalDate startDate;

  @NotNull
  private LocalDate endDate;
}
