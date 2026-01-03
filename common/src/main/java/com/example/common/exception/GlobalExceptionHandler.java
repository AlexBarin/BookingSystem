package com.example.common.exception;

import com.example.common.dto.ErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(AppException.class)
  public ResponseEntity<ErrorDTO> handleAppException(AppException ex, HttpServletRequest request) {
    HttpStatus status = ex.getStatus();
    ErrorDTO body = ErrorDTO.builder()
        .timestamp(Instant.now())
        .status(status.value())
        .error(status.getReasonPhrase())
        .message(ex.getMessage())
        .path(request.getRequestURI())
        .traceId(MDC.get("traceId"))
        .build();

    return ResponseEntity.status(status).body(body);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorDTO> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpServletRequest request
  ) {
    return buildError(ex.getBindingResult(), request);
  }

  @ExceptionHandler(BindException.class)
  public ResponseEntity<ErrorDTO> handleBindException(
      BindException ex,
      HttpServletRequest request
  ) {
    return buildError(ex.getBindingResult(), request);
  }

  private ResponseEntity<ErrorDTO> buildError(BindingResult result, HttpServletRequest request) {
    String message = result.getFieldErrors()
        .stream()
        .findFirst()
        .map(FieldError::getDefaultMessage)
        .orElse("Validation failed");

    ErrorDTO body = ErrorDTO.builder()
        .timestamp(Instant.now())
        .status(400)
        .error("Bad Request")
        .message(message)
        .path(request.getRequestURI())
        .traceId(MDC.get("traceId"))
        .build();

    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorDTO> handleOtherExceptions(Exception ex, HttpServletRequest request) {
    HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

    ErrorDTO body = ErrorDTO.builder()
        .timestamp(Instant.now())
        .status(status.value())
        .error(status.getReasonPhrase())
        .message(ex.getMessage() + " \n" + Arrays.toString(ex.getStackTrace()))//"Internal server error"
        .path(request.getRequestURI())
        .traceId(MDC.get("traceId"))
        .build();

    return ResponseEntity.status(status).body(body);
  }
}
