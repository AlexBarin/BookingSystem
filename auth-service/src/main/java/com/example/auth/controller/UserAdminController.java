package com.example.auth.controller;

import com.example.auth.dto.CreateUserRequest;
import com.example.auth.dto.UpdateUserRequest;
import com.example.auth.dto.UserDTO;
import com.example.auth.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/auth/users")
@RequiredArgsConstructor
public class UserAdminController {

  private final UserService userService;

  @GetMapping
  public List<UserDTO> getAllUsers() {
    return userService.getAllUsers();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserDTO createUser(@Valid @RequestBody CreateUserRequest request) {
    return userService.createUser(request);
  }

  @PatchMapping("/{id}")
  public UserDTO updateUser(@PathVariable Long id,
      @Valid @RequestBody UpdateUserRequest request) {
    return userService.updateUser(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
  }
}
