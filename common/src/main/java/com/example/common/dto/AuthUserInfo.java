package com.example.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthUserInfo {

  /**
   * Идентификатор пользователя из токена
   */
  private Long userId;

  /**
   * Username / логин пользователя
   */
  private String username;

  /**
   * Набор ролей, например: ROLE_USER, ROLE_ADMIN
   */
  private Set<String> roles;
}
