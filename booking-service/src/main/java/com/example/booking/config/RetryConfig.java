package com.example.booking.config;

import com.example.booking.service.Sleeper;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RetryConfig {

  @Bean
  public Sleeper sleeper() {
    return (Duration duration) -> {
      if (duration == null || duration.isZero() || duration.isNegative()) {
        return;
      }
      Thread.sleep(duration.toMillis());
    };
  }
}
