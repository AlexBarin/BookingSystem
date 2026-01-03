package com.example.auth.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("security.jwt")
public class JwtProperties {

  /**
   * Секрет для подписи HMAC-SHA256
   */
  private String secret;

  /**
   * Issuer токена
   */
  private String issuer;

  /**
   * Время жизни токена в секундах
   */
  private long expirationSeconds;
}
