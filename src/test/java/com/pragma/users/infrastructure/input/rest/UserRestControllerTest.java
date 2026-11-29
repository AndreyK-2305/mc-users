package com.pragma.users.infrastructure.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.InvalidCustomerRoleException;
import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.infrastructure.configuration.SecurityConfiguration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.UUID;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserRestController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(roles = "ADMIN")
class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IUserHandler userHandler;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static final String ENDPOINT = "/users/owners";
    private static final String ROLE_ENDPOINT = "/users/{id}/role";
    private static final String CUSTOMER_ENDPOINT = "/users/customers";

    private static final String VALID_REQUEST = """
            {
                "name": "Carlos",
                "lastName": "Perez",
                "documentNumber": "1092000000",
                "phoneNumber": "+573000000000",
                "birthDate": "2000-01-10",
                "email": "owner@test.com",
                "password": "TestPassword123"
            }
            """;

    @Test
    void shouldReturnCreatedWhenRequestIsValid() throws Exception {

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated());

        verify(userHandler).createOwner(any(OwnerRequestDto.class));
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {

        // Arrange
        doThrow(new EmailAlreadyExistsException())
                .when(userHandler)
                .createOwner(any(OwnerRequestDto.class));

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnBadRequestWhenUserIsUnderAge() throws Exception {

        // Arrange
        doThrow(new UnderAgeUserException())
                .when(userHandler)
                .createOwner(any(OwnerRequestDto.class));

        String request = VALID_REQUEST.replace(
                "2000-01-10", "2015-01-10"
        );

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {

        // Arrange
        String request = VALID_REQUEST.replace(
                "owner@test.com", "invalid-email"
        );

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldReturnInternalServerErrorWhenRoleDoesNotExist()
            throws Exception {

        // Arrange
        doThrow(new RoleNotFoundException())
                .when(userHandler)
                .createOwner(any(OwnerRequestDto.class));

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message")
                        .value("Internal role configuration error"));
    }

    @Test
    void shouldReturnOwnerRoleWhenUserExists() throws Exception {
        // Arrange
        Long userId = 1L;
        when(userHandler.getUserRole(userId))
                .thenReturn(new UserRoleResponseDto("OWNER"));

        // Act & Assert
        mockMvc.perform(get(ROLE_ENDPOINT, userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OWNER"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        // Arrange
        Long userId = 2L;
        when(userHandler.getUserRole(userId)).thenThrow(new UserNotFoundException());

        // Act & Assert
        mockMvc.perform(get(ROLE_ENDPOINT, userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithAnonymousUser
    void shouldRegisterCustomerAnonymouslyWithAnEmptyResponse() throws Exception {
        mockMvc.perform(post(CUSTOMER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerRequest().toString()))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        verify(userHandler).createCustomer(any(CustomerRequestDto.class));
    }

    @Test
    @WithAnonymousUser
    void shouldReturnBadRequestForInvalidCustomerRole() throws Exception {
        doThrow(new InvalidCustomerRoleException()).when(userHandler).createCustomer(any());

        mockMvc.perform(post(CUSTOMER_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerRequest().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("roleId must identify the CUSTOMER role"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "lastName", "documentNumber", "phoneNumber", "email", "roleId", "password"})
    @WithAnonymousUser
    void shouldRequireEachCustomerField(String field) throws Exception {
        ObjectNode request = customerRequest();
        request.remove(field);

        mockMvc.perform(post(CUSTOMER_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(request.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).exists());

        verifyNoInteractions(userHandler);
    }

    @ParameterizedTest
    @MethodSource("invalidCustomerFields")
    @WithAnonymousUser
    void shouldValidateCustomerFormatsAndLengths(String field, String value) throws Exception {
        ObjectNode request = customerRequest().put(field, value);

        mockMvc.perform(post(CUSTOMER_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(request.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).exists());

        verifyNoInteractions(userHandler);
    }

    static Stream<Arguments> invalidCustomerFields() {
        return Stream.of(
                Arguments.of("name", "n".repeat(256)),
                Arguments.of("lastName", "l".repeat(256)),
                Arguments.of("documentNumber", "1".repeat(256)),
                Arguments.of("documentNumber", "123A"),
                Arguments.of("phoneNumber", "1".repeat(14)),
                Arguments.of("phoneNumber", "+57 3000000"),
                Arguments.of("email", "invalid-email"),
                Arguments.of("email", "name@" + "a.".repeat(125) + "test"),
                Arguments.of("password", "\u00e1".repeat(36) + "a")
        );
    }

    @Test
    @WithAnonymousUser
    void shouldAcceptPasswordAtTheBcryptByteLimit() throws Exception {
        ObjectNode request = customerRequest().put("password", "\u00e1".repeat(36));

        mockMvc.perform(post(CUSTOMER_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(request.toString()))
                .andExpect(status().isCreated());

        verify(userHandler).createCustomer(any(CustomerRequestDto.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "4.5", "\"4\"", "9223372036854775808"})
    @WithAnonymousUser
    void shouldRequireRoleIdToBeAPositiveInteger(String roleId) throws Exception {
        ObjectNode request = customerRequest().set("roleId", objectMapper.readTree(roleId));

        mockMvc.perform(post(CUSTOMER_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(request.toString()))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userHandler);
    }

    private ObjectNode customerRequest() {
        return objectMapper.createObjectNode()
                .put("name", "Daniel")
                .put("lastName", "Rodriguez")
                .put("documentNumber", "1092000000")
                .put("phoneNumber", "+573000000000")
                .put("email", "customer@example.test")
                .put("roleId", 9827L)
                .put("password", UUID.randomUUID().toString());
    }
}
