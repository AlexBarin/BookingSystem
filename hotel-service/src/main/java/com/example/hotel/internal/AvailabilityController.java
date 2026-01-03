package com.example.hotel.internal;

import com.example.hotel.dto.RoomAvailabilityRequest;
import com.example.hotel.service.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AvailabilityController {

  private final AvailabilityService availabilityService;

  @PostMapping("/api/rooms/{id}/confirm-availability")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('INTERNAL')")
  public void confirmAvailability(@PathVariable("id") Long roomId,
      @RequestBody @Valid RoomAvailabilityRequest request) {
    availabilityService.confirmAvailability(roomId, request);
  }
}
