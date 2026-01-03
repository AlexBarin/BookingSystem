package com.example.booking.repository;

import com.example.booking.entity.Booking;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

  Optional<Booking> findByRequestId(String requestId);

  Page<Booking> findAllByUserId(Long userId, Pageable pageable);

  Optional<Booking> findByIdAndUserId(Long id, Long userId);
}
