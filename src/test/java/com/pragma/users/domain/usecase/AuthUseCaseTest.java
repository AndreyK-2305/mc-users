package com.pragma.users.domain.usecase;

import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.domain.spi.IUserPersistencePort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseTest {

    @Mock
    private IUserPersistencePort userPersistencePort;

    @Mock
    private IPasswordEncodePort passwordEncodePort;

    @Mock
    private ITokenProviderPort tokenProviderPort;

    @InjectMocks
    private AuthUseCase authUseCase;

    @Mock
    private User user;

    @Mock
    private Role role;

    @Test
    void shouldLoginWhenCredentialsAreValid() {

        when(userPersistencePort.findByEmail("owner@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getPassword()).thenReturn("hashedPassword");

        when(passwordEncodePort.matches("1234", "hashedPassword"))
                .thenReturn(true);

        when(user.isEnabled()).thenReturn(true);
        when(user.getId()).thenReturn(1L);
        when(user.getRole()).thenReturn(role);
        when(role.getName()).thenReturn("OWNER");

        when(tokenProviderPort.generateToken(1L, "OWNER"))
                .thenReturn("generated-token");

        String token = authUseCase.login("owner@test.com", "1234");

        assertEquals("generated-token", token);

        verify(tokenProviderPort).generateToken(1L, "OWNER");
    }

    @Test
    void shouldRejectDisabledEmployeeEvenWithCorrectCredentials() {
        String email = "employee@example.test";
        String password = UUID.randomUUID().toString();
        String encodedPassword = UUID.randomUUID().toString();
        Role role = Role.builder()
                .name("EMPLOYEE")
                .description("Restaurant employee")
                .build();
        User employee = User.builder()
                .name("Carlos")
                .lastName("Perez")
                .documentNumber("1234")
                .phoneNumber("+571234")
                .email(email)
                .password(encodedPassword)
                .role(role)
                .enabled(false)
                .build();
        when(userPersistencePort.findByEmail(email)).thenReturn(Optional.of(employee));
        when(passwordEncodePort.matches(password, encodedPassword)).thenReturn(true);

        InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> authUseCase.login(email, password));

        assertEquals("Invalid email or password", exception.getMessage());
        verifyNoInteractions(tokenProviderPort);
    }

    @Test
    void shouldRejectLoginWhenUserDoesNotExist() {

        when(userPersistencePort.findByEmail("owner@test.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authUseCase.login("owner@test.com", "1234")
        );

        verifyNoInteractions(passwordEncodePort, tokenProviderPort);
    }

    @Test
    void shouldRejectLoginWhenPasswordIsIncorrect() {

        when(userPersistencePort.findByEmail("owner@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getPassword()).thenReturn("hashedPassword");

        when(passwordEncodePort.matches("wrongPassword", "hashedPassword"))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authUseCase.login("owner@test.com", "wrongPassword")
        );

        verifyNoInteractions(tokenProviderPort);
    }
}
