package com.example.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDTO {

  /**
   * Время ошибки (UTC)
   */
  private Instant timestamp;

  /**
   * HTTP статус (например 400, 404, 500)
   */
  private int status;

  /**
   * Краткое название ошибки (BAD_REQUEST, NOT_FOUND и т.п.)
   */
  private String error;

  /**
   * Детальное сообщение для клиента
   */
  private String message;

  /**
   * Путь запроса, на котором произошла ошибка
   */
  private String path;

  /**
   * TraceId для корреляции логов
   */
  private String traceId;
}
