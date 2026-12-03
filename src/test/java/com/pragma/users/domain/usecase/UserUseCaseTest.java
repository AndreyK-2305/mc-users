package com.pragma.users.domain.usecase;

import com.pragma.users.domain.exception.*;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserUseCaseTest {

    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IPasswordEncodePort passwordEncodePort;
    @Mock
    private IRolePersistencePort rolePersistencePort;
    @InjectMocks
    private UserUseCase userUseCase;
    private User user;
    @BeforeEach
    void setup(){
        this.user = User.builder()
                .name("Kevin")
                .lastName("James")
                .documentNumber("1092000000")
                .phoneNumber("+573000000000")
                .birthDate(LocalDate.of(2000, 1, 10))
                .email("test@gmail.com")
                .password("1234")
                .build();
    }

    @Test
    void shouldCreateOwnerWhenEmailDoesNotExist(){
        //Arrange
        Role role = Role.builder()
                .name("OWNER")
                .description("Restaurant owner")
                .build();
        when(userPersistencePort.verifyUserByEmail(user.getEmail())).thenReturn(false);
        when(rolePersistencePort.findRoleByName(role.getName())).thenReturn(Optional.of(role));
        when(passwordEncodePort.encode("1234")).thenReturn("anotherPassword");
        //Act
        userUseCase.createOwner(user);
        //Assert
        verify(passwordEncodePort).encode("1234");
        assertEquals("anotherPassword", user.getPassword());
        verify(userPersistencePort).saveUser(user);
        verify(rolePersistencePort).findRoleByName("OWNER");
        assertEquals(role, user.getRole());
    }

    @Test
    void shouldCreateUserWhenEmailAlreadyExist(){
        //Arrange
        when(userPersistencePort.verifyUserByEmail(user.getEmail())).thenReturn(true);
        //Act
        assertThrows(EmailAlreadyExistsException.class, () ->  userUseCase.createOwner(user));
        //Assert
        verify(userPersistencePort, never()).saveUser(any());
        verify(passwordEncodePort, never()).encode(any());
    }

    @Test
    void shouldThrowsExceptionWhenUserIsUnderAge(){
        //Arrange
        user.setBirthDate(LocalDate.now().minusYears(15));
        //Act
        assertThrows(UnderAgeUserException.class, () ->  userUseCase.createOwner(user));
        //Assert
        verifyNoInteractions(
                userPersistencePort,
                passwordEncodePort,
                rolePersistencePort
        );
    }

    @Test
    void shouldThrowsExceptionWhenOwnerRoleDoesNotExist(){
        //Arrange
        when(rolePersistencePort.findRoleByName("OWNER")).
                thenReturn(Optional.empty());
        //Act
        assertThrows(RoleNotFoundException.class, () ->  userUseCase.createOwner(user));
        //Assert
        verify(userPersistencePort, never()).saveUser(any());
    }

    @Test
    void shouldReturnOwnerRoleWhenUserExists() {
        // Arrange
        Long userId = 1L;
        when(userPersistencePort.findRoleNameByUserId(userId))
                .thenReturn(Optional.of("OWNER"));

        // Act
        String role = userUseCase.getUserRole(userId);

        // Assert
        assertEquals("OWNER", role);
    }

    @Test
    void shouldReturnCustomerRoleWhenUserExists() {
        // Arrange
        Long userId = 2L;
        when(userPersistencePort.findRoleNameByUserId(userId))
                .thenReturn(Optional.of("CUSTOMER"));

        // Act
        String role = userUseCase.getUserRole(userId);

        // Assert
        assertEquals("CUSTOMER", role);
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
        // Arrange
        Long userId = 3L;
        when(userPersistencePort.findRoleNameByUserId(userId))
                .thenReturn(Optional.empty());

        // Act
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userUseCase.getUserRole(userId)
        );

        // Assert
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldCreateEnabledCustomerWithResolvedRoleWithoutBirthDate() {
        long roleId = 9827L;
        Role role = Role.builder()
                .id(roleId)
                .name("CUSTOMER")
                .description("Restaurant customer")
                .build();
        user.setBirthDate(null);
        user.setEnabled(false);
        String rawPassword = user.getPassword();
        String encodedPassword = UUID.randomUUID().toString();
        when(rolePersistencePort.findRoleById(roleId)).thenReturn(Optional.of(role));
        when(passwordEncodePort.encode(rawPassword)).thenReturn(encodedPassword);

        userUseCase.createCustomer(user, roleId);

        verify(rolePersistencePort).findRoleById(roleId);
        verify(userPersistencePort).verifyUserByEmail(user.getEmail());
        verify(userPersistencePort).saveUser(user);
        assertEquals(role, user.getRole());
        assertTrue(encodedPassword.equals(user.getPassword()));
        assertTrue(user.isEnabled());
        assertNull(user.getBirthDate());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "OWNER", "EMPLOYEE"})
    void shouldRejectRoleOtherThanCustomer(String name) {
        long roleId = 42L;
        Role role = Role.builder()
                .name(name)
                .description(name)
                .build();
        when(rolePersistencePort.findRoleById(roleId)).thenReturn(Optional.of(role));

        assertThrows(InvalidCustomerRoleException.class, () -> userUseCase.createCustomer(user, roleId));

        verifyNoInteractions(userPersistencePort, passwordEncodePort);
    }

    @Test
    void shouldRejectMissingCustomerRole() {
        long roleId = 42L;
        when(rolePersistencePort.findRoleById(roleId)).thenReturn(Optional.empty());

        assertThrows(InvalidCustomerRoleException.class, () -> userUseCase.createCustomer(user, roleId));

        verifyNoInteractions(userPersistencePort, passwordEncodePort);
    }

    @Test
    void shouldRejectExistingEmailForCustomer() {
        long roleId = 42L;
        Role role = Role.builder()
                .name("CUSTOMER")
                .description("Restaurant customer")
                .build();
        when(rolePersistencePort.findRoleById(roleId)).thenReturn(Optional.of(role));
        when(userPersistencePort.verifyUserByEmail(user.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userUseCase.createCustomer(user, roleId));

        verify(userPersistencePort, never()).saveUser(any());
        verifyNoInteractions(passwordEncodePort);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "3001234567",
            "+573001234567"
    })
    void shouldReturnCustomerPhoneNumber(String phoneNumber) {

        // Arrange
        when(userPersistencePort
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                ))
                .thenReturn(Optional.of(phoneNumber));

        // Act
        String result = userUseCase.getCustomerPhoneNumber(7L);

        // Assert
        assertEquals(phoneNumber, result);

        verify(userPersistencePort)
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                );

        verifyNoMoreInteractions(userPersistencePort);

        verifyNoInteractions(
                passwordEncodePort,
                rolePersistencePort
        );
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void shouldRejectInvalidCustomerId(Long customerId) {

        // Act & Assert
        assertThrows(
                InvalidCustomerIdException.class,
                () -> userUseCase.getCustomerPhoneNumber(customerId)
        );

        verifyNoInteractions(
                userPersistencePort,
                passwordEncodePort,
                rolePersistencePort
        );
    }

    @Test
    void shouldThrowWhenEnabledCustomerDoesNotExist() {

        // Arrange
        when(userPersistencePort
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                ))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                UserNotFoundException.class,
                () -> userUseCase.getCustomerPhoneNumber(7L)
        );

        verify(userPersistencePort)
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                );
    }
    @Test
    void shouldReturnCustomerEmail() {

        // Arrange
        String email = "customer@example.com";

        when(userPersistencePort
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER"))
                .thenReturn(Optional.of(email));

        // Act
        String result = userUseCase.getCustomerEmail(7L);

        // Assert
        assertEquals(email, result);

        verify(userPersistencePort)
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER");

        verifyNoInteractions(passwordEncodePort, rolePersistencePort);
    }

    @Test
    void shouldReturnEmployeeEmail() {

        // Arrange
        String email = "employee@example.com";

        when(userPersistencePort
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE"))
                .thenReturn(Optional.of(email));

        // Act
        String result = userUseCase.getEmployeeEmail(8L);

        // Assert
        assertEquals(email, result);

        verify(userPersistencePort)
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE");

        verifyNoInteractions(passwordEncodePort, rolePersistencePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void shouldRejectInvalidCustomerIdForEmailLookup(Long customerId) {

        assertThrows(
                InvalidCustomerIdException.class,
                () -> userUseCase.getCustomerEmail(customerId)
        );

        verifyNoInteractions(
                userPersistencePort,
                passwordEncodePort,
                rolePersistencePort
        );
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void shouldRejectInvalidEmployeeIdForEmailLookup(Long employeeId) {

        assertThrows(
                InvalidEmployeeIdException.class,
                () -> userUseCase.getEmployeeEmail(employeeId)
        );

        verifyNoInteractions(
                userPersistencePort,
                passwordEncodePort,
                rolePersistencePort
        );
    }

    @Test
    void shouldThrowWhenCustomerEmailIsNotFound() {

        when(userPersistencePort
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER"))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userUseCase.getCustomerEmail(7L)
        );

        verify(userPersistencePort)
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER");
    }

    @Test
    void shouldThrowWhenEmployeeEmailIsNotFound() {

        when(userPersistencePort
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE"))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userUseCase.getEmployeeEmail(8L)
        );

        verify(userPersistencePort)
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE");
    }
}
