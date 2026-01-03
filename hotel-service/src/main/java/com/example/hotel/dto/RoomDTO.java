package com.example.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoomDTO {

  private Long id;

  @NotNull
  private Long hotelId;

  @NotBlank
  private String number;

  private boolean available;

  private long timesBooked;
}
