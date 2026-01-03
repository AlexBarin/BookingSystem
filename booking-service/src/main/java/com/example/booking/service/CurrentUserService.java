package com.example.booking.service;

import com.example.common.dto.AuthUserInfo;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

  public AuthUserInfo fromJwt(Jwt jwt) {
    if (jwt == null) {
      return AuthUserInfo.builder().roles(Set.of()).build();
    }

    Long userId = extractUserId(jwt.getClaim("userId"));
    String username = jwt.getSubject();
    List<String> rolesClaim = jwt.getClaimAsStringList("roles");
    Set<String> roles = rolesClaim == null ? Set.of() : rolesClaim.stream()
        .filter(r -> r != null && !r.isBlank())
        .map(String::trim)
        .map(r -> r.startsWith("ROLE_") ? r : ("ROLE_" + r))
        .collect(java.util.stream.Collectors.toCollection(HashSet::new));

    return AuthUserInfo.builder()
        .userId(userId)
        .username(username)
        .roles(roles)
        .build();
  }

  public boolean isAdmin(AuthUserInfo user) {
    return user != null && user.getRoles() != null && user.getRoles().contains("ROLE_ADMIN");
  }

  private Long extractUserId(Object claimValue) {
    if (claimValue == null) {
      return null;
    }
    if (claimValue instanceof Long v) {
      return v;
    }
    if (claimValue instanceof Integer v) {
      return v.longValue();
    }
    if (claimValue instanceof String v) {
      try {
        return Long.parseLong(v);
      } catch (NumberFormatException ignored) {
        return null;
      }
    }
    if (claimValue instanceof Number v) {
      return v.longValue();
    }
    return null;
  }
}
