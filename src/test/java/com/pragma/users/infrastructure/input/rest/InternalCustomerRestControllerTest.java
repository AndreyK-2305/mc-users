package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.response.CustomerContactResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.InvalidCustomerIdException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.infrastructure.configuration.SecurityConfiguration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InternalCustomerRestController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = {
        "internal.customer-contact-token=test-contact-token",
        "internal.service-token=test-employee-token"
})
class InternalCustomerRestControllerTest {

    private static final String ENDPOINT =
            "/internal/customers/{customerId}/contact";

    private static final String TOKEN_HEADER =
            "X-Service-Token";

    private static final String CONTACT_TOKEN =
            "test-contact-token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IUserHandler userHandler;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @ParameterizedTest
    @ValueSource(strings = {
            "3001234567",
            "+573001234567"
    })
    void shouldReturnCustomerContactWithValidServiceToken(
            String phoneNumber
    ) throws Exception {

        // Arrange
        when(userHandler.getCustomerContact(7L))
                .thenReturn(
                        new CustomerContactResponseDto(
                                7L,
                                phoneNumber
                        )
                );

        // Act & Assert
        mockMvc.perform(
                        get(ENDPOINT, 7L)
                                .header(TOKEN_HEADER, CONTACT_TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(7))
                .andExpect(jsonPath("$.phoneNumber").value(phoneNumber))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(header().string(
                        "Cache-Control",
                        "no-store"
                ));

        verify(userHandler).getCustomerContact(7L);

        verifyNoInteractions(jwtDecoder);
    }

    @Test
    void shouldRejectRequestWithoutServiceToken()
            throws Exception {

        mockMvc.perform(get(ENDPOINT, 7L))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "invalid-token",
            "test-employee-token"
    })
    void shouldRejectInvalidServiceToken(String token)
            throws Exception {

        mockMvc.perform(
                        get(ENDPOINT, 7L)
                                .header(TOKEN_HEADER, token)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldRejectDuplicatedServiceTokenHeaders()
            throws Exception {

        mockMvc.perform(
                        get(ENDPOINT, 7L)
                                .header(
                                        TOKEN_HEADER,
                                        CONTACT_TOKEN,
                                        CONTACT_TOKEN
                                )
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldRejectBearerTokenWithoutServiceCredential()
            throws Exception {

        mockMvc.perform(
                        get(ENDPOINT, 7L)
                                .header(
                                        "Authorization",
                                        "Bearer example-jwt-token"
                                )
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(
                userHandler,
                jwtDecoder
        );
    }

    @Test
    void shouldReturnNotFoundWhenCustomerDoesNotExist()
            throws Exception {

        // Arrange
        when(userHandler.getCustomerContact(7L))
                .thenThrow(new UserNotFoundException());

        // Act & Assert
        mockMvc.perform(
                        get(ENDPOINT, 7L)
                                .header(TOKEN_HEADER, CONTACT_TOKEN)
                )
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.message")
                                .value("User not found")
                );

        verify(userHandler).getCustomerContact(7L);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void shouldReturnBadRequestForInvalidCustomerId(
            long customerId
    ) throws Exception {

        // Arrange
        when(userHandler.getCustomerContact(customerId))
                .thenThrow(new InvalidCustomerIdException());

        // Act & Assert
        mockMvc.perform(
                        get(ENDPOINT, customerId)
                                .header(TOKEN_HEADER, CONTACT_TOKEN)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Customer ID must be positive"
                ));

        verify(userHandler)
                .getCustomerContact(customerId);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",
            "1.5",
            "9223372036854775808"
    })
    void shouldRejectMalformedCustomerId(String customerId)
            throws Exception {

        mockMvc.perform(
                        get(ENDPOINT, customerId)
                                .header(TOKEN_HEADER, CONTACT_TOKEN)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldRejectPostMethodEvenWithValidServiceToken()
            throws Exception {

        mockMvc.perform(
                        post(ENDPOINT, 7L)
                                .header(TOKEN_HEADER, CONTACT_TOKEN)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }


}