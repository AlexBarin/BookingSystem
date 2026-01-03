package com.example.common.util;

import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@UtilityClass
public class DateUtil {

  private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

  public LocalDate parseIsoDate(String value) {
    return LocalDate.parse(value, ISO_DATE);
  }

  public String formatIsoDate(LocalDate date) {
    return date.format(ISO_DATE);
  }
}
