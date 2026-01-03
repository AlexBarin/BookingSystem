package com.example.booking.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.booking.entity.Booking;
import com.example.booking.entity.BookingStatus;
import com.example.booking.repository.BookingRepository;
import com.example.booking.service.client.HotelServiceClient;
import com.example.common.exception.AppException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
    "booking.saga.initial-backoff=0ms",
    "booking.saga.compensation-backoff=0ms",
    "booking.saga.max-attempts=3"
})
@AutoConfigureMockMvc
class BookingControllerTest {

  @Autowired
  MockMvc mockMvc;

  @Autowired
  BookingRepository bookingRepository;

  @org.springframework.boot.test.mock.mockito.MockBean
  HotelServiceClient hotelServiceClient;

  @BeforeEach
  void setUp() {
    bookingRepository.deleteAll();
  }

  @Test
  void getBookings_whenNoToken_then401() throws Exception {
    mockMvc.perform(get("/api/bookings"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void getBookings_whenUser_thenOnlyOwnBookingsAndPagination() throws Exception {
    bookingRepository.saveAll(List.of(
        Booking.builder()
            .userId(1L).roomId(1L)
            .startDate(LocalDate.parse("2030-01-01")).endDate(LocalDate.parse("2030-01-02"))
            .status(BookingStatus.CONFIRMED).requestId("r1").createdAt(Instant.now())
            .build(),
        Booking.builder()
            .userId(1L).roomId(2L)
            .startDate(LocalDate.parse("2030-01-03")).endDate(LocalDate.parse("2030-01-04"))
            .status(BookingStatus.CONFIRMED).requestId("r2").createdAt(Instant.now())
            .build(),
        Booking.builder()
            .userId(2L).roomId(3L)
            .startDate(LocalDate.parse("2030-01-05")).endDate(LocalDate.parse("2030-01-06"))
            .status(BookingStatus.CONFIRMED).requestId("r3").createdAt(Instant.now())
            .build()
    ));

    mockMvc.perform(get("/api/bookings?page=0&size=20&sort=id,asc")
            .with(jwt()
                .jwt(jwt -> jwt
                    .subject("alice")
                    .claim("userId", 1L)
                    .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements", is(2)))
        .andExpect(jsonPath("$.content.length()", is(2)))
        .andExpect(jsonPath("$.content[0].userId", is(1)))
        .andExpect(jsonPath("$.content[1].userId", is(1)));
  }

  @Test
  void createBooking_whenSuccess_then201AndConfirmed() throws Exception {
    doNothing().when(hotelServiceClient).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    mockMvc.perform(post("/api/bookings")
            .with(jwt()
                .jwt(jwt -> jwt
                    .subject("alice")
                    .claim("userId", 1L)
                    .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .contentType("application/json")
            .content("""
                {"roomId":1,"startDate":"2030-01-10","endDate":"2030-01-12"}
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.roomId", is(1)))
        .andExpect(jsonPath("$.userId", is(1)))
        .andExpect(jsonPath("$.status", is("CONFIRMED")))
        .andExpect(jsonPath("$.requestId").exists());

    List<Booking> saved = bookingRepository.findAll();
    org.junit.jupiter.api.Assertions.assertEquals(1, saved.size());
    org.junit.jupiter.api.Assertions.assertEquals(BookingStatus.CONFIRMED, saved.get(0).getStatus());
  }

  @Test
  void createBooking_whenRoomNotAvailable_then409AndCancelledInDb() throws Exception {
    doThrow(new AppException(HttpStatus.CONFLICT, "ROOM_NOT_AVAILABLE", "Room 1 is not available"))
        .when(hotelServiceClient).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));
    doNothing().when(hotelServiceClient).release(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    mockMvc.perform(post("/api/bookings")
            .with(jwt()
                .jwt(jwt -> jwt
                    .subject("alice")
                    .claim("userId", 1L)
                    .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .contentType("application/json")
            .content("""
                {"roomId":1,"startDate":"2030-01-10","endDate":"2030-01-12"}
                """))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status", is(409)))
        .andExpect(jsonPath("$.message", containsString("Room 1")));

    verify(hotelServiceClient, times(1)).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));
    // safe best-effort compensation (idempotent by requestId)
    verify(hotelServiceClient, times(1)).release(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    List<Booking> saved = bookingRepository.findAll();
    org.junit.jupiter.api.Assertions.assertEquals(1, saved.size());
    org.junit.jupiter.api.Assertions.assertEquals(BookingStatus.CANCELLED, saved.get(0).getStatus());
  }

  @Test
  void createBooking_whenHotelTimeout_then503AndCompensationExecuted() throws Exception {
    doThrow(new AppException(HttpStatus.GATEWAY_TIMEOUT, "HOTEL_SERVICE_TIMEOUT", "timeout"))
        .when(hotelServiceClient).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    doNothing().when(hotelServiceClient).release(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    mockMvc.perform(post("/api/bookings")
            .with(jwt()
                .jwt(jwt -> jwt
                    .subject("alice")
                    .claim("userId", 1L)
                    .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .contentType("application/json")
            .content("""
                {"roomId":1,"startDate":"2030-01-10","endDate":"2030-01-12"}
                """))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.status", is(503)))
        .andExpect(jsonPath("$.message", containsString("Failed to confirm booking")));

    // retries: 3 attempts by default
    verify(hotelServiceClient, times(3)).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));
    // compensation executed
    verify(hotelServiceClient, times(1)).release(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    List<Booking> saved = bookingRepository.findAll();
    org.junit.jupiter.api.Assertions.assertEquals(1, saved.size());
    org.junit.jupiter.api.Assertions.assertEquals(BookingStatus.CANCELLED, saved.get(0).getStatus());
  }

  @Test
  void createBooking_whenRepeatedRequestId_thenIdempotentAndNoSecondHotelCall() throws Exception {
    doNothing().when(hotelServiceClient).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    String requestId = "client-idempotency-key-1";

    MvcResult first = mockMvc.perform(post("/api/bookings")
            .header("X-Request-Id", requestId)
            .with(jwt()
                .jwt(jwt -> jwt
                    .subject("alice")
                    .claim("userId", 1L)
                    .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .contentType("application/json")
            .content("""
                {"roomId":1,"startDate":"2030-01-10","endDate":"2030-01-12"}
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status", is("CONFIRMED")))
        .andReturn();

    MvcResult second = mockMvc.perform(post("/api/bookings")
            .header("X-Request-Id", requestId)
            .with(jwt()
                .jwt(jwt -> jwt
                    .subject("alice")
                    .claim("userId", 1L)
                    .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .contentType("application/json")
            .content("""
                {"roomId":1,"startDate":"2030-01-10","endDate":"2030-01-12"}
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status", is("CONFIRMED")))
        .andReturn();

    // There must be only one booking in DB
    org.junit.jupiter.api.Assertions.assertEquals(1, bookingRepository.count());

    // hotel confirm should be called only once
    verify(hotelServiceClient, times(1)).confirmAvailability(eq(1L), anyString(), any(LocalDate.class), any(LocalDate.class));

    // Compare stable fields instead of full JSON (createdAt precision may differ)
    String firstId = com.jayway.jsonpath.JsonPath.read(first.getResponse().getContentAsString(), "$.id").toString();
    String secondId = com.jayway.jsonpath.JsonPath.read(second.getResponse().getContentAsString(), "$.id").toString();
    org.junit.jupiter.api.Assertions.assertEquals(firstId, secondId);

    String firstReq = com.jayway.jsonpath.JsonPath.read(first.getResponse().getContentAsString(), "$.requestId");
    String secondReq = com.jayway.jsonpath.JsonPath.read(second.getResponse().getContentAsString(), "$.requestId");
    org.junit.jupiter.api.Assertions.assertEquals(firstReq, secondReq);
  }
}
