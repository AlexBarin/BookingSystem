package com.example.booking.service;

import com.example.booking.dto.BookingDTO;
import com.example.booking.dto.BookingPageResponse;
import com.example.booking.dto.CreateBookingRequest;
import com.example.booking.entity.Booking;
import com.example.booking.entity.BookingStatus;
import com.example.booking.mapper.BookingMapper;
import com.example.booking.repository.BookingRepository;
import com.example.booking.service.client.HotelServiceClient;
import com.example.common.dto.AuthUserInfo;
import com.example.common.exception.AppException;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

  private final BookingRepository bookingRepository;
  private final BookingMapper bookingMapper;
  private final BookingValidationService validationService;
  private final BookingSagaService bookingSagaService;
  private final CurrentUserService currentUserService;
  private final HotelServiceClient hotelServiceClient;

  public BookingDTO createBooking(CreateBookingRequest request, AuthUserInfo user, String requestIdHeader) {
    validationService.validateCreateRequest(request);

    if (user == null || user.getUserId() == null) {
      throw new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "userId claim is missing");
    }

    String requestId = normalizeRequestId(requestIdHeader);

    Optional<Booking> existing = bookingRepository.findByRequestId(requestId);
    if (existing.isPresent()) {
      Booking booking = existing.get();
      // protect against accidental collisions
      if (!currentUserService.isAdmin(user) && !user.getUserId().equals(booking.getUserId())) {
        throw new AppException(HttpStatus.FORBIDDEN, "REQUEST_ID_FORBIDDEN",
            "requestId already used by another user");
      }
      log.info("Idempotent hit: return existing booking: bookingId={}, requestId={}",
          booking.getId(), booking.getRequestId());
      return bookingMapper.toDto(booking);
    }

    Booking booking = Booking.builder()
        .userId(user.getUserId())
        .roomId(request.getRoomId())
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .status(BookingStatus.PENDING)
        .requestId(requestId)
        .build();

    try {
      booking = bookingRepository.save(booking);
    } catch (DataIntegrityViolationException ex) {
      // Concurrent idempotent requests might race on unique(request_id).
      Booking winner = bookingRepository.findByRequestId(requestId)
          .orElseThrow(() -> ex);
      log.info("Idempotent race detected. Return existing booking: bookingId={}, requestId={}",
          winner.getId(), winner.getRequestId());
      return bookingMapper.toDto(winner);
    }

    log.info("Booking created with PENDING status: bookingId={}, userId={}, roomId={}, requestId={}",
        booking.getId(), booking.getUserId(), booking.getRoomId(), booking.getRequestId());

    Booking processed = bookingSagaService.processNewBooking(booking);
    return bookingMapper.toDto(processed);
  }

  public BookingPageResponse getBookings(AuthUserInfo user, int page, int size, String sort) {
    Long userId = requireUserId(user);
    Pageable pageable = PageRequest.of(page, size, parseSort(sort));

    Page<Booking> bookingsPage = currentUserService.isAdmin(user)
        ? bookingRepository.findAll(pageable)
        : bookingRepository.findAllByUserId(userId, pageable);

    return new BookingPageResponse(
        bookingMapper.toDtoList(bookingsPage.getContent()),
        bookingsPage.getNumber(),
        bookingsPage.getSize(),
        bookingsPage.getTotalElements(),
        bookingsPage.getTotalPages()
    );
  }

  public BookingDTO getBookingById(Long bookingId, AuthUserInfo user) {
    requireUserId(user);
    Booking booking = getBookingOrThrow(bookingId, user);
    return bookingMapper.toDto(booking);
  }

  public void cancelBooking(Long bookingId, AuthUserInfo user) {
    requireUserId(user);
    Booking booking = getBookingOrThrow(bookingId, user);

    if (booking.getStatus() == BookingStatus.CANCELLED) {
      return;
    }

    booking.setStatus(BookingStatus.CANCELLED);
    bookingRepository.save(booking);

    log.info("Booking cancelled by user: bookingId={}, roomId={}, requestId={}",
        booking.getId(), booking.getRoomId(), booking.getRequestId());

    // Best-effort release in hotel-service
    try {
      hotelServiceClient.release(
          booking.getRoomId(),
          booking.getRequestId(),
          booking.getStartDate(),
          booking.getEndDate()
      );
    } catch (Exception ex) {
      log.warn("Failed to release room after cancellation: bookingId={}, roomId={}, requestId={}, reason={}",
          booking.getId(), booking.getRoomId(), booking.getRequestId(), ex.toString());
    }
  }

  private Sort parseSort(String sort) {
    // sort format: field,(asc|desc). Examples: createdAt,desc  | id,asc
    String field = "createdAt";
    Sort.Direction dir = Sort.Direction.DESC;

    if (sort != null && !sort.isBlank()) {
      String[] parts = sort.split(",", 2);
      if (parts.length >= 1 && !parts[0].isBlank()) {
        field = parts[0].trim();
      }
      if (parts.length == 2 && !parts[1].isBlank()) {
        dir = Sort.Direction.fromOptionalString(parts[1].trim()).orElse(Sort.Direction.DESC);
      }
    }

    // allowlist to avoid accidental exposure of internal fields
    if (!switch (field) {
      case "id", "createdAt", "startDate", "endDate", "status", "roomId" -> true;
      default -> false;
    }) {
      field = "createdAt";
    }

    return Sort.by(new Sort.Order(dir, field));
  }

  private Booking getBookingOrThrow(Long bookingId, AuthUserInfo user) {
    Optional<Booking> maybeBooking = currentUserService.isAdmin(user)
        ? bookingRepository.findById(bookingId)
        : bookingRepository.findByIdAndUserId(bookingId, user.getUserId());

    return maybeBooking.orElseThrow(() -> new AppException(
        HttpStatus.NOT_FOUND,
        "BOOKING_NOT_FOUND",
        "Booking " + bookingId + " not found"
    ));
  }

  private Long requireUserId(AuthUserInfo user) {
    if (user == null || user.getUserId() == null) {
      throw new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "userId claim is missing");
    }
    return user.getUserId();
  }

  private String normalizeRequestId(String header) {
    if (header != null && !header.isBlank()) {
      return header.trim();
    }
    return UUID.randomUUID().toString();
  }
}
