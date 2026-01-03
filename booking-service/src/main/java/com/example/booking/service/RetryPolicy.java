package com.example.booking.service;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetryPolicy {

  private final Sleeper sleeper;

  @FunctionalInterface
  public interface CheckedRunnable {
    void run() throws Exception;
  }

  public void runWithRetry(
      String operationName,
      int maxAttempts,
      Duration initialBackoff,
      double backoffMultiplier,
      Predicate<Exception> retryOnException,
      CheckedRunnable action
  ) throws Exception {

    Objects.requireNonNull(operationName, "operationName");
    Objects.requireNonNull(retryOnException, "retryOnException");
    Objects.requireNonNull(action, "action");

    if (maxAttempts < 1) {
      throw new IllegalArgumentException("maxAttempts must be >= 1");
    }

    Duration backoff = initialBackoff == null ? Duration.ZERO : initialBackoff;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        action.run();
        return;
      } catch (Exception ex) {
        boolean shouldRetry = attempt < maxAttempts && retryOnException.test(ex);
        if (!shouldRetry) {
          throw ex;
        }

        log.warn("Operation '{}' failed (attempt {}/{}). Backoff={}ms. reason={}",
            operationName, attempt, maxAttempts, backoff.toMillis(), ex.toString());

        try {
          sleeper.sleep(backoff);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw ie;
        }

        backoff = multiply(backoff, backoffMultiplier);
      }
    }
  }

  private Duration multiply(Duration duration, double multiplier) {
    if (duration == null) {
      return Duration.ZERO;
    }
    if (multiplier <= 0) {
      return Duration.ZERO;
    }
    long nextMillis = Math.round(duration.toMillis() * multiplier);
    if (nextMillis < 0) {
      nextMillis = Long.MAX_VALUE;
    }
    return Duration.ofMillis(nextMillis);
  }
}
