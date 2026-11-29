package com.pragma.users.infrastructure.out.security.adapter;

import com.pragma.users.domain.spi.ITokenProviderPort;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.time.Instant;
import java.util.List;

@RequiredArgsConstructor
public class JwtTokenAdapter implements ITokenProviderPort {

    private final JwtEncoder jwtEncoder;

    @Override
    public String generateToken(Long userId, String role) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mc-users")
                .subject(userId.toString())
                .audience(List.of("food-court"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .claim("role", role)
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}