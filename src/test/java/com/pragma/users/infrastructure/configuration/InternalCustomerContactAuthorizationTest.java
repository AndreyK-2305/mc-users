package com.pragma.users.infrastructure.configuration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class InternalCustomerContactAuthorizationTest {

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void shouldDenyAccessWhenServiceTokenIsNotConfigured(
            String configuredToken
    ) {

        // Arrange
        InternalCustomerContactAuthorization authorization =
                new InternalCustomerContactAuthorization(
                        configuredToken
                );

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                "X-Service-Token",
                "any-token"
        );

        RequestAuthorizationContext context =
                new RequestAuthorizationContext(request);

        // Act
        AuthorizationDecision decision =
                authorization.authorize(
                        () -> null,
                        context
                );

        // Assert
        assertNotNull(decision);
        assertFalse(decision.isGranted());
    }
}