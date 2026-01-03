package com.example.hotel.controller;

import com.example.hotel.dto.RoomStatsDTO;
import com.example.hotel.service.RoomStatsService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms/stats")
@RequiredArgsConstructor
public class RoomStatsController {

  private final RoomStatsService roomStatsService;

  @GetMapping
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public List<RoomStatsDTO> stats(
      @RequestParam Long hotelId,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
  ) {
    return roomStatsService.getStats(hotelId, from, to);
  }
}
