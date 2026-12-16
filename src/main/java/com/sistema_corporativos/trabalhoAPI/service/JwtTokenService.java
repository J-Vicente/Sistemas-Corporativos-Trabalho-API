package com.sistema_corporativos.trabalhoAPI.service;

import com.sistema_corporativos.trabalhoAPI.dto.response.TokenResponse;
import com.sistema_corporativos.trabalhoAPI.model.Usuario;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {
  private final JwtEncoder jwtEncoder;
  private final long expirationMillis;

  public JwtTokenService(
      JwtEncoder jwtEncoder, @Value("${app.security.jwt.expiration-ms}") long expirationMillis) {
    this.jwtEncoder = jwtEncoder;
    this.expirationMillis = expirationMillis;
  }

  public TokenResponse createToken(Usuario user) {
    Instant issuedAt = Instant.now();
    Instant expiresAt = issuedAt.plusMillis(expirationMillis);
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(user.getEmail())
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .claim("role", user.getTipo().name())
            .build();
    String token =
        jwtEncoder
            .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    return new TokenResponse(token, "Bearer", expirationMillis / 1000, user.getTipo());
  }
}
