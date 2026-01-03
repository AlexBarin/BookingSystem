package com.example.auth.service;

import com.example.auth.dto.CreateUserRequest;
import com.example.auth.dto.UpdateUserRequest;
import com.example.auth.dto.UserDTO;
import com.example.auth.entity.Role;
import com.example.auth.entity.User;
import com.example.auth.mapper.UserMapper;
import com.example.auth.repository.UserRepository;
import com.example.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final UserMapper userMapper;

  public List<UserDTO> getAllUsers() {
    return userRepository.findAll().stream()
        .map(userMapper::toDto)
        .toList();
  }

  public UserDTO createUser(CreateUserRequest request) {
    if (userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
      throw new AppException(HttpStatus.BAD_REQUEST, "USER_ALREADY_EXISTS",
          "Username exists");
    }

    Role role = parseRole(request.getRole());

    User user = User.builder()
        .username(request.getUsername())
        .password(passwordEncoder.encode(request.getPassword()))
        .role(role)
        .build();

    userRepository.save(user);
    return userMapper.toDto(user);
  }

  public UserDTO updateUser(Long id, UpdateUserRequest request) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
            "User not found"));

    if (StringUtils.hasText(request.getPassword())) {
      user.setPassword(passwordEncoder.encode(request.getPassword()));
    }

    if (StringUtils.hasText(request.getRole())) {
      user.setRole(parseRole(request.getRole()));
    }

    userRepository.save(user);
    return userMapper.toDto(user);
  }

  public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
      throw new AppException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
          "User not found");
    }
    userRepository.deleteById(id);
  }

  private Role parseRole(String roleValue) {
    try {
      return Role.valueOf(roleValue);
    } catch (IllegalArgumentException ex) {
      throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_ROLE",
          "Invalid role: " + roleValue);
    }
  }
}
