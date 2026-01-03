package com.example.gateway.config;

import com.example.gateway.filter.LoggingFilter;
import com.example.gateway.filter.TraceIdGatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

  @Bean
  public RouteLocator routes(RouteLocatorBuilder builder,
      LoggingFilter logging,
      TraceIdGatewayFilter traceId) {

    return builder.routes()

        // -------- AUTH SERVICE ----------
        .route("auth-service", r -> r.path("/api/auth/**")
            .filters(f -> f
                .filter(traceId.apply(new Object()))
                .filter(logging.apply(new Object()))
            )
            .uri("lb://auth-service"))

        // -------- BOOKING SERVICE ----------
        .route("booking-service", r -> r.path("/api/bookings/**")
            .filters(f -> f
                .filter(traceId.apply(new Object()))
                .filter(logging.apply(new Object()))
            )
            .uri("lb://booking-service"))

        // -------- HOTEL MANAGEMENT SERVICE ----------
        .route("hotel-service", r -> r.path("/api/hotels/**", "/api/rooms/**")
            .filters(f -> f
                .filter(traceId.apply(new Object()))
                .filter(logging.apply(new Object()))
            )
            .uri("lb://hotel-service"))

        .build();
  }
}
