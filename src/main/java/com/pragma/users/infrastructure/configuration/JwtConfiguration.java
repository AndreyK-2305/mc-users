package com.pragma.users.infrastructure.configuration;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;

import java.io.IOException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Configuration
public class JwtConfiguration {

    @Bean
    public JwtEncoder jwtEncoder(
            @Value("${security.jwt.private-key}") Resource privateKey,
            @Value("${security.jwt.public-key}") Resource publicKey
    ) throws IOException {

        try (var privateStream = privateKey.getInputStream();
             var publicStream = publicKey.getInputStream()) {

            RSAPrivateKey rsaPrivateKey =
                    RsaKeyConverters.pkcs8().convert(privateStream);

            RSAPublicKey rsaPublicKey =
                    RsaKeyConverters.x509().convert(publicStream);

            RSAKey rsaKey = new RSAKey.Builder(rsaPublicKey)
                    .privateKey(rsaPrivateKey)
                    .build();

            return new NimbusJwtEncoder(
                    new ImmutableJWKSet<>(new JWKSet(rsaKey))
            );
        }
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${security.jwt.public-key}") Resource publicKey
    ) throws IOException {

        try (var publicStream = publicKey.getInputStream()) {

            RSAPublicKey rsaPublicKey =
                    RsaKeyConverters.x509().convert(publicStream);

            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withPublicKey(rsaPublicKey)
                    .build();

            OAuth2TokenValidator<Jwt> issuerValidator =
                    JwtValidators.createDefaultWithIssuer("mc-users");

            OAuth2TokenValidator<Jwt> audienceValidator =
                    new JwtClaimValidator<List<String>>(
                            "aud",
                            audience -> audience != null
                                    && audience.contains("food-court")
                    );

            OAuth2TokenValidator<Jwt> expirationValidator =
                    new JwtClaimValidator<Instant>(
                            "exp", Objects::nonNull
                    );

            OAuth2TokenValidator<Jwt> roleValidator =
                    new JwtClaimValidator<String>(
                            "role",
                            role -> role != null && List.of(
                                    "ADMIN",
                                    "OWNER",
                                    "EMPLOYEE",
                                    "CUSTOMER"
                            ).contains(role)
                    );

            OAuth2TokenValidator<Jwt> subjectValidator =
                    new JwtClaimValidator<String>(
                            "sub",
                            JwtConfiguration::isValidSubject
                    );

            decoder.setJwtValidator(
                    new DelegatingOAuth2TokenValidator<>(
                            issuerValidator,
                            audienceValidator,
                            expirationValidator,
                            roleValidator,
                            subjectValidator
                    )
            );

            return decoder;
        }
    }

    private static boolean isValidSubject(String subject) {

        if (subject == null) {
            return false;
        }

        try {
            return Long.parseLong(subject) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}