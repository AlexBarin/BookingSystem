package com.example.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {

  /**
   * HTTP статус, который нужно вернуть клиенту
   */
  private final HttpStatus status;

  /**
   * Внутренний код ошибки (опционально, для логов или UI)
   */
  private final String errorCode;

  public AppException(HttpStatus status, String message) {
    super(message);
    this.status = status;
    this.errorCode = null;
  }

  public AppException(HttpStatus status, String errorCode, String message) {
    super(message);
    this.status = status;
    this.errorCode = errorCode;
  }
}
