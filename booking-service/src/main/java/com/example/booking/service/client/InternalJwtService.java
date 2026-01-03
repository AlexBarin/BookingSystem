package com.example.booking.service.client;

import com.example.booking.security.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InternalJwtService {

  private final JwtProperties properties;

  /**
   * Generates a short-lived JWT for service-to-service calls.
   *
   * <p>It contains role INTERNAL so hotel-service internal endpoints can be protected.
   */
  public String generateInternalToken() {
    Instant now = Instant.now();
    Instant expiresAt = now.plusSeconds(60);

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(properties.getIssuer())
        .issuedAt(now)
        .expiresAt(expiresAt)
        .subject("booking-service")
        .claim("roles", List.of("INTERNAL"))
        .claim("userId", 0)
        .build();

    byte[] keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
    SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");

    NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    JwsHeader jwsHeader = JwsHeader.with(() -> "HS256").build();

    JwtEncoderParameters params = JwtEncoderParameters.from(jwsHeader, claims);
    Jwt jwt = encoder.encode(params);
    return jwt.getTokenValue();
  }
}
