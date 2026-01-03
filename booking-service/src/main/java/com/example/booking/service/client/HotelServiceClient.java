package com.example.booking.service.client;

import com.example.booking.config.HotelClientProperties;
import com.example.common.exception.AppException;
import com.example.common.tracing.TraceIdFilter;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelServiceClient {

  private final RestTemplate restTemplate;
  private final HotelClientProperties properties;
  private final InternalJwtService internalJwtService;

  @CircuitBreaker(name = "hotelService", fallbackMethod = "confirmAvailabilityFallback")
  public void confirmAvailability(Long roomId, String requestId, LocalDate startDate, LocalDate endDate) {
    post(roomId, requestId, startDate, endDate, "/confirm-availability", true);
  }

  @CircuitBreaker(name = "hotelService", fallbackMethod = "releaseFallback")
  public void release(Long roomId, String requestId, LocalDate startDate, LocalDate endDate) {
    post(roomId, requestId, startDate, endDate, "/release", false);
  }

  @SuppressWarnings("unused")
  private void confirmAvailabilityFallback(Long roomId, String requestId, LocalDate startDate, LocalDate endDate,
      Throwable ex) {
    if (ex instanceof CallNotPermittedException) {
      throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, "HOTEL_SERVICE_UNAVAILABLE",
          "Hotel service is unavailable (circuit breaker)");
    }
    if (ex instanceof RuntimeException re) {
      throw re;
    }
    throw new RuntimeException(ex);
  }

  @SuppressWarnings("unused")
  private void releaseFallback(Long roomId, String requestId, LocalDate startDate, LocalDate endDate, Throwable ex) {
    log.warn("Hotel release skipped (circuit breaker): roomId={}, requestId={}, cause={}",
        roomId, requestId, ex.toString());
  }

  private void post(Long roomId, String requestId, LocalDate startDate, LocalDate endDate,
      String suffix, boolean strict) {
    String url = properties.getBaseUrl() + "/api/rooms/" + roomId + suffix;

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));

    // propagate trace id for correlation
    Optional.ofNullable(MDC.get(TraceIdFilter.TRACE_ID_MDC_KEY))
        .ifPresent(traceId -> headers.add(TraceIdFilter.TRACE_ID_HEADER, traceId));

    // internal service-to-service auth
    headers.setBearerAuth(internalJwtService.generateInternalToken());

    RoomAvailabilityRequest body = new RoomAvailabilityRequest(requestId, startDate, endDate);
    HttpEntity<RoomAvailabilityRequest> entity = new HttpEntity<>(body, headers);

    try {
      restTemplate.postForEntity(url, entity, Void.class);
    } catch (HttpClientErrorException ex) {
      HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());

      if (status == HttpStatus.CONFLICT) {
        throw new AppException(HttpStatus.CONFLICT, "ROOM_NOT_AVAILABLE",
            "Room " + roomId + " is not available");
      }
      if (status == HttpStatus.NOT_FOUND) {
        throw new AppException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND",
            "Room " + roomId + " not found");
      }

      // For compensation we treat any 4xx as a warning (best-effort).
      if (!strict) {
        log.warn("Hotel-service returned {} for {} (roomId={}, requestId={}). Body: {}",
            status.value(), suffix, roomId, requestId, ex.getResponseBodyAsString());
        return;
      }

      throw new AppException(HttpStatus.BAD_GATEWAY, "HOTEL_SERVICE_4XX",
          "Hotel service rejected the request");
    } catch (HttpServerErrorException ex) {
      // Retryable by SagaCoordinator
      throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, "HOTEL_SERVICE_5XX",
          "Hotel service error while processing the request");
    } catch (ResourceAccessException ex) {
      // Usually timeouts / connection errors -> retryable
      throw new AppException(HttpStatus.GATEWAY_TIMEOUT, "HOTEL_SERVICE_TIMEOUT",
          "Hotel service timeout while processing the request");
    } catch (RestClientException ex) {
      throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, "HOTEL_SERVICE_ERROR",
          "Hotel service call failed");
    }
  }
}
