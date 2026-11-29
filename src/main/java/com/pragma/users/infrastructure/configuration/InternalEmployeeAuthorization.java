package com.pragma.users.infrastructure.configuration;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Enumeration;
import java.util.function.Supplier;

final class InternalEmployeeAuthorization {

    static final String TOKEN_HEADER = "X-Service-Token";

    private final byte[] expectedDigest;

    InternalEmployeeAuthorization(String serviceToken) {
        expectedDigest = serviceToken.isBlank() ? null : digest(serviceToken);
    }

    AuthorizationDecision authorize(Supplier<Authentication> authentication, RequestAuthorizationContext context) {
        Authentication principal = authentication.get();
        if (expectedDigest == null || !(principal instanceof JwtAuthenticationToken) || !principal.isAuthenticated()
                || principal.getAuthorities().stream().noneMatch(authority -> "ROLE_OWNER".equals(authority.getAuthority()))) {
            return new AuthorizationDecision(false);
        }
        Enumeration<String> credentials = context.getRequest().getHeaders(TOKEN_HEADER);
        if (!credentials.hasMoreElements()) {
            return new AuthorizationDecision(false);
        }
        String credential = credentials.nextElement();
        return new AuthorizationDecision(!credentials.hasMoreElements()
                && MessageDigest.isEqual(expectedDigest, digest(credential)));
    }

    private static byte[] digest(String token) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
