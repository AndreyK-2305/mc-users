package com.pragma.users.infrastructure.out.security.adapter;

import com.pragma.users.infrastructure.configuration.JwtConfiguration;
import com.pragma.users.support.RsaTestKeys;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenAdapterTest {

    private static JwtTokenAdapter tokenAdapter;
    private static JwtEncoder encoder;
    private static JwtDecoder decoder;

    @BeforeAll
    static void setUp() throws Exception {

        RsaTestKeys keys = RsaTestKeys.generate();
        JwtConfiguration configuration = new JwtConfiguration();

        encoder = configuration.jwtEncoder(keys.privateKey(), keys.publicKey());
        decoder = configuration.jwtDecoder(keys.publicKey());

        tokenAdapter = new JwtTokenAdapter(encoder);
    }

    @Test
    void shouldGenerateAndValidateToken() {

        String token = tokenAdapter.generateToken(1L, "OWNER");

        Jwt jwt = decoder.decode(token);

        assertEquals("1", jwt.getSubject());
        assertEquals("OWNER", jwt.getClaimAsString("role"));
        assertEquals("mc-users", jwt.getClaimAsString("iss"));
        assertTrue(jwt.getAudience().contains("food-court"));

        assertEquals(
                jwt.getIssuedAt().plusSeconds(1800),
                jwt.getExpiresAt()
        );

        assertEquals("RS256", jwt.getHeaders().get("alg"));
    }

    @Test
    void shouldRejectTamperedToken() {

        String token = tokenAdapter.generateToken(1L, "OWNER");

        String[] parts = token.split("\\.");

        String payload = new String(
                Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8
        );

        String modifiedPayload = payload.replace("OWNER", "ADMIN");

        assertNotEquals(payload, modifiedPayload);

        String encodedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        modifiedPayload.getBytes(StandardCharsets.UTF_8)
                );

        String tamperedToken =
                parts[0] + "." + encodedPayload + "." + parts[2];

        assertThrows(
                JwtException.class,
                () -> decoder.decode(tamperedToken)
        );
    }

    @Test
    void shouldRejectExpiredToken() {

        String token = generateCustomToken(
                "mc-users",
                "food-court",
                Instant.now().minusSeconds(120)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectInvalidIssuer() {

        String token = generateCustomToken(
                "another-service",
                "food-court",
                Instant.now().plusSeconds(1800)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectInvalidAudience() {

        String token = generateCustomToken(
                "mc-users",
                "another-application",
                Instant.now().plusSeconds(1800)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectTokenWithoutExpiration() {

        String token = generateCustomToken(
                "mc-users",
                "food-court",
                null
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    @Test
    void shouldRejectTokenSignedWithADifferentKey() throws Exception {
        RsaTestKeys keys = RsaTestKeys.generate();
        JwtEncoder otherEncoder = new JwtConfiguration()
                .jwtEncoder(keys.privateKey(), keys.publicKey());
        String token = new JwtTokenAdapter(otherEncoder).generateToken(1L, "ADMIN");

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "UNKNOWN", "admin", "ROLE_ADMIN"})
    void shouldRejectInvalidRole(String role) {
        String token = generateCustomToken(
                "mc-users", "food-court", Instant.now().plusSeconds(1800), "1", role
        );

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "0", "-1", "alice", "9223372036854775808"})
    void shouldRejectInvalidSubject(String subject) {
        String token = generateCustomToken(
                "mc-users", "food-court", Instant.now().plusSeconds(1800), subject, "ADMIN"
        );

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    private String generateCustomToken(
            String issuer,
            String audience,
            Instant expiration
    ) {
        return generateCustomToken(issuer, audience, expiration, "1", "OWNER");
    }

    private String generateCustomToken(
            String issuer, String audience, Instant expiration, String subject, String role
    ) {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .issuedAt(Instant.now().minusSeconds(300));

        if (expiration != null) {
            claims.expiresAt(expiration);
        }
        if (subject != null) {
            claims.subject(subject);
        }
        if (role != null) {
            claims.claim("role", role);
        }

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(header, claims.build())
        ).getTokenValue();
    }

}
