package com.example.booking.saga;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SagaContext {
  Long bookingId;
  Long roomId;
  Long userId;
  LocalDate startDate;
  LocalDate endDate;
  String requestId;
}
