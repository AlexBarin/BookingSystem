package com.example.booking;

import com.example.booking.config.BookingSagaProperties;
import com.example.booking.config.HotelClientProperties;
import com.example.booking.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "com.example")
@EnableDiscoveryClient
@EnableConfigurationProperties({
    JwtProperties.class,
    HotelClientProperties.class,
    BookingSagaProperties.class
})
public class BookingServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(BookingServiceApplication.class, args);
  }
}
