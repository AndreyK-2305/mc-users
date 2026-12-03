package com.pragma.users.infrastructure.out.security.adapter;

import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.infrastructure.constants.JwtConstants;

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
                .issuer(JwtConstants.ISSUER)
                .subject(userId.toString())
                .audience(List.of(JwtConstants.AUDIENCE))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(JwtConstants.LIFETIME_SECONDS))
                .claim(JwtConstants.ROLE_CLAIM, role)
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .type(JwtConstants.TYPE)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
