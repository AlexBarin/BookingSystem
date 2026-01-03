package com.example.booking.service;

import com.example.booking.entity.Booking;
import com.example.booking.entity.BookingStatus;
import com.example.booking.repository.BookingRepository;
import com.example.booking.saga.SagaContext;
import com.example.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingSagaService {

  private final SagaCoordinator sagaCoordinator;
  private final BookingRepository bookingRepository;

  /**
   * Executes booking saga synchronously.
   *
   * <p>On success: booking becomes CONFIRMED.
   * <p>On failure: booking becomes CANCELLED and compensation is executed.
   */
  public Booking processNewBooking(Booking booking) {
    SagaContext context = SagaContext.builder()
        .bookingId(booking.getId())
        .userId(booking.getUserId())
        .roomId(booking.getRoomId())
        .startDate(booking.getStartDate())
        .endDate(booking.getEndDate())
        .requestId(booking.getRequestId())
        .build();

    try {
      sagaCoordinator.execute(context);
      booking.setStatus(BookingStatus.CONFIRMED);
      bookingRepository.save(booking);

      log.info("Booking confirmed: bookingId={}, roomId={}, requestId={}",
          booking.getId(), booking.getRoomId(), booking.getRequestId());
      return booking;
    } catch (Exception ex) {
      booking.setStatus(BookingStatus.CANCELLED);
      bookingRepository.save(booking);

      log.warn("Booking cancelled due to saga failure: bookingId={}, roomId={}, requestId={}, reason={}",
          booking.getId(), booking.getRoomId(), booking.getRequestId(), ex.toString());

      // If hotel-service returned a meaningful client error (e.g. 409), propagate it.
      if (ex instanceof AppException appEx && appEx.getStatus().is4xxClientError()) {
        throw appEx;
      }

      // Otherwise, hide internal details from client.
      throw new AppException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "BOOKING_CONFIRM_FAILED",
          "Failed to confirm booking " + booking.getId() + ". Please try again later"
      );
    }
  }
}
