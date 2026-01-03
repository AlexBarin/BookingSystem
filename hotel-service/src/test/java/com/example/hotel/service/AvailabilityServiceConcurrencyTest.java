package com.example.hotel.service;

import com.example.common.exception.AppException;
import com.example.hotel.dto.RoomAvailabilityRequest;
import com.example.hotel.entity.Hotel;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.HotelRepository;
import com.example.hotel.repository.RoomRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

@SpringBootTest(properties = {
    "spring.sql.init.mode=never",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AvailabilityServiceConcurrencyTest {

  @Autowired
  AvailabilityService availabilityService;

  @Autowired
  HotelRepository hotelRepository;

  @Autowired
  RoomRepository roomRepository;

  @Test
  void confirmAvailability_parallelRequests_onlyOneWins() throws Exception {
    Hotel hotel = hotelRepository.save(Hotel.builder()
        .name("Test Hotel")
        .address("Test Address")
        .build());

    Room room = roomRepository.save(Room.builder()
        .hotel(hotel)
        .number("101")
        .available(true)
        .timesBooked(0)
        .build());

    LocalDate start = LocalDate.parse("2030-01-10");
    LocalDate end = LocalDate.parse("2030-01-12");

    CountDownLatch startLatch = new CountDownLatch(1);
    AtomicInteger success = new AtomicInteger(0);
    AtomicInteger conflicts = new AtomicInteger(0);

    var executor = Executors.newFixedThreadPool(2);

    List<Future<?>> futures = new ArrayList<>();

    for (int i = 0; i < 2; i++) {
      final String requestId = "req-" + i;
      futures.add(executor.submit(() -> {
        RoomAvailabilityRequest req = new RoomAvailabilityRequest();
        req.setRequestId(requestId);
        req.setStartDate(start);
        req.setEndDate(end);

        try {
          startLatch.await(3, TimeUnit.SECONDS);
          availabilityService.confirmAvailability(room.getId(), req);
          success.incrementAndGet();
        } catch (AppException ex) {
          if (ex.getStatus() == HttpStatus.CONFLICT) {
            conflicts.incrementAndGet();
          } else {
            throw ex;
          }
        } catch (InterruptedException ex) {
          Thread.currentThread().interrupt();
        }
      }));
    }

    startLatch.countDown();

    for (Future<?> f : futures) {
      f.get(5, TimeUnit.SECONDS);
    }

    executor.shutdown();

    Assertions.assertEquals(1, success.get(), "Only one confirmation should succeed");
    Assertions.assertEquals(1, conflicts.get(), "Second confirmation must conflict due to overlap");

    Room reloaded = roomRepository.findById(room.getId()).orElseThrow();
    Assertions.assertEquals(1, reloaded.getTimesBooked());
  }

  @Test
  void confirmAvailability_idempotentRequestId_doesNotIncrementTimesBookedTwice() {
    Hotel hotel = hotelRepository.save(Hotel.builder()
        .name("Test Hotel 2")
        .address("Test Address 2")
        .build());

    Room room = roomRepository.save(Room.builder()
        .hotel(hotel)
        .number("102")
        .available(true)
        .timesBooked(0)
        .build());

    RoomAvailabilityRequest req = new RoomAvailabilityRequest();
    req.setRequestId("same-request-id");
    req.setStartDate(LocalDate.parse("2030-02-01"));
    req.setEndDate(LocalDate.parse("2030-02-03"));

    availabilityService.confirmAvailability(room.getId(), req);
    availabilityService.confirmAvailability(room.getId(), req);

    Room reloaded = roomRepository.findById(room.getId()).orElseThrow();
    Assertions.assertEquals(1, reloaded.getTimesBooked());
  }
}
