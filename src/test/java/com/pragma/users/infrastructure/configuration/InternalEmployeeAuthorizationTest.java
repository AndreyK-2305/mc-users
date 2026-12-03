package com.pragma.users.infrastructure.configuration;

import com.pragma.users.infrastructure.constants.HttpConstants;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

class InternalEmployeeAuthorizationTest {

    @Test
    void shouldDenyAnAuthenticatedOwnerWhenNoInternalCredentialIsConfigured() {
        var request = new MockHttpServletRequest();
        request.addHeader(HttpConstants.SERVICE_TOKEN_HEADER, UUID.randomUUID().toString());
        Jwt jwt = Jwt.withTokenValue(UUID.randomUUID().toString()).header("alg", "RS256").subject("1").build();
        var owner = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_OWNER")));

        var authorization = new InternalEmployeeAuthorization("");

        assertFalse(authorization.authorize(() -> owner, new RequestAuthorizationContext(request)).isGranted());
    }
}
