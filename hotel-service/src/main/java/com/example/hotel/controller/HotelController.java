package com.example.hotel.controller;

import com.example.hotel.dto.HotelDTO;
import com.example.hotel.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

  private final HotelService hotelService;

  @GetMapping
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public List<HotelDTO> getAll() {
    return hotelService.getAll();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('ADMIN')")
  public HotelDTO create(@RequestBody @Valid HotelDTO dto) {
    return hotelService.create(dto);
  }
}
