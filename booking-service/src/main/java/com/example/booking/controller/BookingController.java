package com.example.booking.controller;

import com.example.booking.dto.BookingDTO;
import com.example.booking.dto.BookingPageResponse;
import com.example.booking.dto.CreateBookingRequest;
import com.example.booking.service.BookingService;
import com.example.booking.service.CurrentUserService;
import com.example.common.dto.AuthUserInfo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

  private final BookingService bookingService;
  private final CurrentUserService currentUserService;

  /**
   * Creates a booking using a two-phase saga:
   * PENDING -> CONFIRMED / CANCELLED.
   */
  @PostMapping
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public ResponseEntity<BookingDTO> create(
      @RequestBody @Valid CreateBookingRequest request,
      @AuthenticationPrincipal Jwt jwt,
      @RequestHeader(value = "X-Request-Id", required = false) String requestId
  ) {
    AuthUserInfo user = currentUserService.fromJwt(jwt);
    BookingDTO created = bookingService.createBooking(request, user, requestId);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public BookingPageResponse getAll(
      @AuthenticationPrincipal Jwt jwt,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(required = false) String sort
  ) {
    AuthUserInfo user = currentUserService.fromJwt(jwt);
    return bookingService.getBookings(user, page, size, sort);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public BookingDTO getById(@PathVariable("id") Long bookingId,
      @AuthenticationPrincipal Jwt jwt) {
    AuthUserInfo user = currentUserService.fromJwt(jwt);
    return bookingService.getBookingById(bookingId, user);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void cancel(@PathVariable("id") Long bookingId,
      @AuthenticationPrincipal Jwt jwt) {
    AuthUserInfo user = currentUserService.fromJwt(jwt);
    bookingService.cancelBooking(bookingId, user);
  }
}
