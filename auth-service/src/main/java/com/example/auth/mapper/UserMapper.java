package com.example.auth.mapper;

import com.example.auth.dto.UserDTO;
import com.example.auth.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

  @Mapping(target = "role", expression = "java(user.getRole().name())")
  UserDTO toDto(User user);
}
