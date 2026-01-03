package com.example.booking.service.client;

import com.example.common.exception.AppException;
import java.util.function.Predicate;
import org.springframework.http.HttpStatus;

/**
 * Records only transient errors (timeouts, 5xx) as failures for the circuit breaker.
 * Business conflicts like 409 ROOM_NOT_AVAILABLE should not trip the circuit.
 */
public class HotelServiceCircuitBreakerPredicate implements Predicate<Throwable> {

  @Override
  public boolean test(Throwable throwable) {
    if (throwable instanceof AppException app) {
      HttpStatus status = app.getStatus();
      return status.is5xxServerError()
          || status == HttpStatus.GATEWAY_TIMEOUT
          || status == HttpStatus.REQUEST_TIMEOUT
          || status == HttpStatus.SERVICE_UNAVAILABLE;
    }
    return true;
  }
}
