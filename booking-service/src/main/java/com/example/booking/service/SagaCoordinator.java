package com.example.booking.service;

import com.example.booking.config.BookingSagaProperties;
import com.example.booking.saga.CompensationStep;
import com.example.booking.saga.ConfirmAvailabilityStep;
import com.example.booking.saga.SagaContext;
import com.example.common.exception.AppException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaCoordinator {

  private final BookingSagaProperties properties;
  private final RetryPolicy retryPolicy;
  private final ConfirmAvailabilityStep confirmAvailabilityStep;
  private final CompensationStep compensationStep;

  public void execute(SagaContext context) throws Exception {
    try {
      retryPolicy.runWithRetry(
          "confirm-availability",
          properties.getMaxAttempts(),
          properties.getInitialBackoff(),
          properties.getBackoffMultiplier(),
          this::isRetryable,
          () -> confirmAvailabilityStep.execute(context)
      );
    } catch (Exception ex) {
      log.warn("Saga confirm failed. Start compensation: bookingId={}, roomId={}, requestId={}, reason={}",
          context.getBookingId(), context.getRoomId(), context.getRequestId(), ex.toString());

      if (shouldCompensate(ex)) {
        try {
          retryPolicy.runWithRetry(
              "release",
              properties.getCompensationMaxAttempts(),
              properties.getCompensationBackoff(),
              1.0,
              this::isRetryable,
              () -> compensationStep.execute(context)
          );
        } catch (Exception compEx) {
          // compensation is best-effort; we should not hide the original reason
          log.error("Compensation failed: bookingId={}, roomId={}, requestId={}, reason={}",
              context.getBookingId(), context.getRoomId(), context.getRequestId(), compEx.toString(), compEx);
        }
      } else {
        log.info("Compensation skipped (safe client error): bookingId={}, roomId={}, requestId={}",
            context.getBookingId(), context.getRoomId(), context.getRequestId());
      }

      throw ex;
    }
  }

  private boolean isRetryable(Exception ex) {
    if (ex instanceof CallNotPermittedException) {
      return false;
    }

    if (ex instanceof AppException appException) {
      HttpStatus status = appException.getStatus();
      // 4xx are considered non-retryable (e.g. ROOM_NOT_AVAILABLE)
      return status.is5xxServerError()
          || status == HttpStatus.REQUEST_TIMEOUT
          || status == HttpStatus.GATEWAY_TIMEOUT
          || status == HttpStatus.SERVICE_UNAVAILABLE;
    }

    // Unknown errors (timeouts, IO, etc.) are retryable by default
    return true;
  }

  /**
   * Compensation (release) is best-effort.
   *
   * <p>Hotel-service uses requestId idempotency, so calling release is safe even after 4xx —
   * it will just no-op if nothing was reserved for this requestId.
   */
  private boolean shouldCompensate(Exception ex) {
    if (ex instanceof CallNotPermittedException) {
      return true;
    }
    if (ex instanceof AppException appException) {
      HttpStatus status = appException.getStatus();
      // we always try to compensate unless it is a pure validation error in booking-service layer
      return status != HttpStatus.BAD_REQUEST;
    }
    return true;
  }
}
