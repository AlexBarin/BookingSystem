package com.example.auth.service;

import com.example.auth.entity.User;
import com.example.auth.security.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

  private final JwtProperties properties;

  public String generateToken(User user) {
    Instant now = Instant.now();
    Instant expiresAt = now.plusSeconds(properties.getExpirationSeconds());

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(properties.getIssuer())
        .issuedAt(now)
        .expiresAt(expiresAt)
        .subject(user.getUsername())
        .claim("userId", user.getId())
        .claim("roles", List.of(user.getRole().name()))
        .build();

    byte[] keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
    SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");

    NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    JwsHeader jwsHeader = JwsHeader.with(() -> "HS256").build();

    JwtEncoderParameters params = JwtEncoderParameters.from(jwsHeader, claims);
    Jwt jwt = encoder.encode(params);

    return jwt.getTokenValue();
  }

  public Instant getExpirationInstant() {
    return Instant.now().plusSeconds(properties.getExpirationSeconds());
  }
}
