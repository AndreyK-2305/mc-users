package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.response.UserEmailResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.InvalidCustomerIdException;
import com.pragma.users.domain.exception.InvalidEmployeeIdException;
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

@WebMvcTest(InternalUserEmailRestController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = {
        "internal.user-email-token=test-email-token",
        "internal.customer-contact-token=test-contact-token",
        "internal.service-token=test-employee-token"
})
class InternalUserEmailRestControllerTest {

    private static final String CUSTOMER_ENDPOINT =
            "/internal/customers/{userId}/email";

    private static final String EMPLOYEE_ENDPOINT =
            "/internal/employees/{userId}/email";

    private static final String TOKEN_HEADER =
            "X-Service-Token";

    private static final String EMAIL_TOKEN =
            "test-email-token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IUserHandler userHandler;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldReturnCustomerEmail() throws Exception {

        String email = "customer@example.com";

        when(userHandler.getCustomerEmail(7L))
                .thenReturn(new UserEmailResponseDto(7L, email));

        mockMvc.perform(
                        get(CUSTOMER_ENDPOINT, 7L)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(header().string(
                        "Cache-Control", "no-store"
                ));

        verify(userHandler).getCustomerEmail(7L);
        verifyNoInteractions(jwtDecoder);
    }

    @Test
    void shouldReturnEmployeeEmail() throws Exception {

        String email = "employee@example.com";

        when(userHandler.getEmployeeEmail(8L))
                .thenReturn(new UserEmailResponseDto(8L, email));

        mockMvc.perform(
                        get(EMPLOYEE_ENDPOINT, 8L)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(8))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(header().string(
                        "Cache-Control", "no-store"
                ));

        verify(userHandler).getEmployeeEmail(8L);
        verifyNoInteractions(jwtDecoder);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            CUSTOMER_ENDPOINT,
            EMPLOYEE_ENDPOINT
    })
    void shouldRejectMissingServiceToken(String endpoint)
            throws Exception {

        mockMvc.perform(get(endpoint, 7L))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "invalid-token",
            "test-contact-token",
            "test-employee-token"
    })
    void shouldRejectInvalidServiceToken(String token)
            throws Exception {

        mockMvc.perform(
                        get(CUSTOMER_ENDPOINT, 7L)
                                .header(TOKEN_HEADER, token)
                )
                .andExpect(status().isUnauthorized());

        mockMvc.perform(
                        get(EMPLOYEE_ENDPOINT, 8L)
                                .header(TOKEN_HEADER, token)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            CUSTOMER_ENDPOINT,
            EMPLOYEE_ENDPOINT
    })
    void shouldRejectDuplicatedServiceTokenHeaders(String endpoint)
            throws Exception {

        mockMvc.perform(
                        get(endpoint, 7L)
                                .header(
                                        TOKEN_HEADER,
                                        EMAIL_TOKEN,
                                        EMAIL_TOKEN
                                )
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            CUSTOMER_ENDPOINT,
            EMPLOYEE_ENDPOINT
    })
    void shouldRejectBearerTokenWithoutServiceCredential(
            String endpoint
    ) throws Exception {

        mockMvc.perform(
                        get(endpoint, 7L)
                                .header(
                                        "Authorization",
                                        "Bearer example-jwt-token"
                                )
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler, jwtDecoder);
    }

    @Test
    void shouldReturnNotFoundWhenCustomerDoesNotExist()
            throws Exception {

        when(userHandler.getCustomerEmail(7L))
                .thenThrow(new UserNotFoundException());

        mockMvc.perform(
                        get(CUSTOMER_ENDPOINT, 7L)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "User not found"
                ));
    }

    @Test
    void shouldReturnNotFoundWhenEmployeeDoesNotExist()
            throws Exception {

        when(userHandler.getEmployeeEmail(8L))
                .thenThrow(new UserNotFoundException());

        mockMvc.perform(
                        get(EMPLOYEE_ENDPOINT, 8L)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "User not found"
                ));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void shouldReturnBadRequestForInvalidCustomerId(long userId)
            throws Exception {

        when(userHandler.getCustomerEmail(userId))
                .thenThrow(new InvalidCustomerIdException());

        mockMvc.perform(
                        get(CUSTOMER_ENDPOINT, userId)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Customer ID must be positive"
                ));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void shouldReturnBadRequestForInvalidEmployeeId(long userId)
            throws Exception {

        when(userHandler.getEmployeeEmail(userId))
                .thenThrow(new InvalidEmployeeIdException());

        mockMvc.perform(
                        get(EMPLOYEE_ENDPOINT, userId)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Employee ID must be positive"
                ));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc",
            "1.5",
            "9223372036854775808"
    })
    void shouldRejectMalformedUserId(String userId)
            throws Exception {

        mockMvc.perform(
                        get(CUSTOMER_ENDPOINT, userId)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isBadRequest());

        mockMvc.perform(
                        get(EMPLOYEE_ENDPOINT, userId)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userHandler);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            CUSTOMER_ENDPOINT,
            EMPLOYEE_ENDPOINT
    })
    void shouldRejectPostMethodEvenWithValidServiceToken(
            String endpoint
    ) throws Exception {

        mockMvc.perform(
                        post(endpoint, 7L)
                                .header(TOKEN_HEADER, EMAIL_TOKEN)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userHandler);
    }
}