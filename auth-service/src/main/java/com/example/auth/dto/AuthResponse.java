package com.example.auth.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AuthResponse {

  /**
   * Сам JWT токен
   */
  private String accessToken;

  /**
   * Тип токена (обычно Bearer)
   */
  private String tokenType;

  /**
   * Время истечения токена (UTC)
   */
  private Instant expiresAt;
}
