package com.example.auth.service;

import com.example.auth.dto.AuthResponse;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.entity.Role;
import com.example.auth.entity.User;
import com.example.auth.repository.UserRepository;
import com.example.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthResponse register(RegisterRequest request) {
    if (userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
      throw new AppException(HttpStatus.BAD_REQUEST, "USER_ALREADY_EXISTS",
          "Username exists");
    }

    User user = User.builder()
        .username(request.getUsername())
        .password(passwordEncoder.encode(request.getPassword()))
        .role(Role.USER)
        .build();

    userRepository.save(user);

    String token = jwtService.generateToken(user);
    Instant expiresAt = jwtService.getExpirationInstant();

    return AuthResponse.builder()
        .accessToken(token)
        .tokenType("Bearer")
        .expiresAt(expiresAt)
        .build();
  }

  public AuthResponse login(LoginRequest request) {
    User user = userRepository.findByUsernameIgnoreCase(request.getUsername())
        .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS",
            "Login or password is incorrect"));

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
      throw new AppException(HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS",
          "Login or password is incorrect");
    }

    String token = jwtService.generateToken(user);
    Instant expiresAt = jwtService.getExpirationInstant();

    return AuthResponse.builder()
        .accessToken(token)
        .tokenType("Bearer")
        .expiresAt(expiresAt)
        .build();
  }
}
