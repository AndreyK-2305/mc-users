package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.infrastructure.configuration.SecurityConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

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

    @MockitoBean
    private IUserHandler userHandler;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static final String ENDPOINT = "/users/owners";
    private static final String ROLE_ENDPOINT = "/users/{id}/role";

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
}
