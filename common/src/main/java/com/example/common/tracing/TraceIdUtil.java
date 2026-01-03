package com.example.common.tracing;

import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class TraceIdUtil {

  public static String generateTraceId() {
    return UUID.randomUUID().toString();
  }
}

