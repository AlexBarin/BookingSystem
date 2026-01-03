package com.example.booking.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookingPageResponse {
  private List<BookingDTO> content;
  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
}
