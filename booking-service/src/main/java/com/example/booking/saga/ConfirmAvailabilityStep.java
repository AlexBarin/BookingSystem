package com.example.booking.saga;

import com.example.booking.service.client.HotelServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConfirmAvailabilityStep implements SagaStep {

  private final HotelServiceClient hotelServiceClient;

  @Override
  public void execute(SagaContext context) {
    log.info("Saga step CONFIRM_AVAILABILITY started: bookingId={}, userId={}, roomId={}, requestId={}",
        context.getBookingId(), context.getUserId(), context.getRoomId(), context.getRequestId());

    hotelServiceClient.confirmAvailability(
        context.getRoomId(),
        context.getRequestId(),
        context.getStartDate(),
        context.getEndDate()
    );

    log.info("Saga step CONFIRM_AVAILABILITY finished: bookingId={}, requestId={}",
        context.getBookingId(), context.getRequestId());
  }
}
