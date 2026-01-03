package com.example.hotel.dto;

import lombok.Data;

@Data
public class RecommendedRoomDTO {

  private Long roomId;
  private Long hotelId;
  private String hotelName;
  private String roomNumber;
  private long timesBooked;
}
