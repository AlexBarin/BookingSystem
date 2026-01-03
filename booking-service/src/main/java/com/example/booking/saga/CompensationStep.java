package com.example.booking.saga;

import com.example.booking.service.client.HotelServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompensationStep implements SagaStep {

  private final HotelServiceClient hotelServiceClient;

  @Override
  public void execute(SagaContext context) {
    log.info("Saga step COMPENSATION started: bookingId={}, roomId={}, requestId={}",
        context.getBookingId(), context.getRoomId(), context.getRequestId());

    hotelServiceClient.release(
        context.getRoomId(),
        context.getRequestId(),
        context.getStartDate(),
        context.getEndDate()
    );

    log.info("Saga step COMPENSATION finished: bookingId={}, requestId={}",
        context.getBookingId(), context.getRequestId());
  }
}
