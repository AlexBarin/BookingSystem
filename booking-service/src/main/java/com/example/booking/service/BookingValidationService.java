package com.example.booking.service;

import com.example.booking.dto.CreateBookingRequest;
import com.example.common.exception.AppException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BookingValidationService {

  private static final long MAX_STAY_DAYS = 30;

  public void validateCreateRequest(CreateBookingRequest request) {
    if (request == null) {
      throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Request body is required");
    }

    LocalDate start = request.getStartDate();
    LocalDate end = request.getEndDate();

    if (start != null && end != null && !end.isAfter(start)) {
      throw new AppException(
          HttpStatus.BAD_REQUEST,
          "INVALID_DATES",
          "endDate must be after startDate"
      );
    }

    if (start != null && end != null && end.isAfter(start)) {
      long stayDays = ChronoUnit.DAYS.between(start, end);
      if (stayDays > MAX_STAY_DAYS) {
        throw new AppException(
            HttpStatus.BAD_REQUEST,
            "INVALID_DATES",
            "Stay cannot exceed " + MAX_STAY_DAYS + " days"
        );
      }
    }

    log.debug("CreateBookingRequest validated: roomId={}, startDate={}, endDate={}",
        request.getRoomId(), request.getStartDate(), request.getEndDate());
  }
}
