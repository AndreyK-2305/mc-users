package com.pragma.users.infrastructure.configuration;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.pragma.users.domain.constants.UserConstants;
import com.pragma.users.infrastructure.constants.InfrastructureProperties;
import com.pragma.users.infrastructure.constants.JwtConstants;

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
            @Value(InfrastructureProperties.JWT_PRIVATE_KEY) Resource privateKey,
            @Value(InfrastructureProperties.JWT_PUBLIC_KEY) Resource publicKey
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
            @Value(InfrastructureProperties.JWT_PUBLIC_KEY) Resource publicKey
    ) throws IOException {

        try (var publicStream = publicKey.getInputStream()) {

            RSAPublicKey rsaPublicKey =
                    RsaKeyConverters.x509().convert(publicStream);

            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withPublicKey(rsaPublicKey)
                    .build();

            OAuth2TokenValidator<Jwt> issuerValidator =
                    JwtValidators.createDefaultWithIssuer(JwtConstants.ISSUER);

            OAuth2TokenValidator<Jwt> audienceValidator =
                    new JwtClaimValidator<List<String>>(
                            JwtClaimNames.AUD,
                            audience -> audience != null
                                    && audience.contains(JwtConstants.AUDIENCE)
                    );

            OAuth2TokenValidator<Jwt> expirationValidator =
                    new JwtClaimValidator<Instant>(
                            JwtClaimNames.EXP, Objects::nonNull
                    );

            OAuth2TokenValidator<Jwt> roleValidator =
                    new JwtClaimValidator<String>(
                            JwtConstants.ROLE_CLAIM,
                            role -> role != null && JwtConstants.ALLOWED_ROLES.contains(role)
                    );

            OAuth2TokenValidator<Jwt> subjectValidator =
                    new JwtClaimValidator<String>(
                            JwtClaimNames.SUB,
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
            return Long.parseLong(subject) >= UserConstants.MINIMUM_USER_ID;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
