package com.example.auth.dto;

import lombok.Data;

import java.time.Instant;

@Data
public class UserDTO {

  private Long id;
  private String username;
  private String role;
  private Instant createdAt;
}
