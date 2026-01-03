package com.example.hotel.dto;

import lombok.Data;

@Data
public class RoomStatsDTO {
  private Long roomId;
  private String roomNumber;
  private long timesBooked;
  private long bookingsCount;
  private long occupiedDays;
  private double occupancyRate;
}
