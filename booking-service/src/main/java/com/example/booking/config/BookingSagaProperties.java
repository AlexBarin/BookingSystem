package com.example.booking.config;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Retry/backoff settings for the two-phase booking saga.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "booking.saga")
public class BookingSagaProperties {

  /**
   * How many times we try to confirm availability in hotel-service.
   */
  private int maxAttempts = 3;

  /**
   * First backoff duration between retries.
   */
  private Duration initialBackoff = Duration.ofMillis(200);

  /**
   * Next backoff = previousBackoff * multiplier.
   */
  private double backoffMultiplier = 2.0;

  /**
   * Compensation (release) retry attempts.
   */
  private int compensationMaxAttempts = 2;

  /**
   * Backoff for compensation (release) retries.
   */
  private Duration compensationBackoff = Duration.ofMillis(100);
}
