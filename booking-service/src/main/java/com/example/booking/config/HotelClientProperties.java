package com.example.booking.config;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties for calling Hotel Service from Booking Service.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "hotel-client")
public class HotelClientProperties {

  /**
   * Base URL of hotel-service. With Eureka + LoadBalancer usually: http://hotel-service
   */
  private String baseUrl = "http://hotel-service";

  private Duration connectTimeout = Duration.ofSeconds(2);
  private Duration readTimeout = Duration.ofSeconds(2);
}
