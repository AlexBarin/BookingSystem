package com.example.auth.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {

  /**
   * Новый пароль (опционально)
   */
  @Size(min = 6, max = 100)
  private String password;

  /**
   * Новая роль (ROLE_USER / ROLE_ADMIN), опционально
   */
  private String role;
}
