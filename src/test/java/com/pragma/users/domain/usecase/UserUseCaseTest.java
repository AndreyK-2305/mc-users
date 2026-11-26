package com.pragma.users.domain.usecase;

import com.pragma.users.domain.model.User;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserUseCaseTest {

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncodePort passwordEncodePort;
    @InjectMocks
    private UserUseCase userUseCase;
    private User user;
    @BeforeEach
    void setup(){
        Role role = new Role("Owner", "Restaurant owner");
        this.user = new User(
                "Kevin",
                "Jaimes",
                "1092000000",
                "+573000000000",
                LocalDate.of(2000,1,10),
                "test@gmail.com",
                "1234",
                role
        );
    }

    @Test
    void shouldCreateUserWhenEmailDoesNotExist(){
        //Arrange
        when(userPersistencePort.verifyUserByEmail(user.getEmail())).thenReturn(false);
        when(passwordEncodePort.encode("1234")).thenReturn("anotherPassword");
        //Act
        userUseCase.createUser(user);
        //Assert
        verify(passwordEncodePort).encode("1234");
        assertEquals("anotherPassword", user.getPassword());
        verify(userPersistencePort).saveUser(user);

    }

    @Test
    void shouldCreateUserWhenEmailAlreadyExist(){
        //Arrange
        when(userPersistencePort.verifyUserByEmail(user.getEmail())).thenReturn(true);
        //Act
        assertThrows(EmailAlreadyExistsException.class, () ->  userUseCase.createUser(user));
        //Assert
        verify(userPersistencePort, never()).saveUser(any());
        verify(passwordEncodePort, never()).encode(any());
    }

    @Test
    void shouldThrowsExceptionWhenUserIsUnderAge(){
        //Arrange
        user.setBirthDate(LocalDate.now().minusYears(15));
        //Act
        assertThrows(UnderAgeUserException.class, () ->  userUseCase.createUser(user));
        //Assert
        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(userPersistencePort, passwordEncodePort);
    }
}
