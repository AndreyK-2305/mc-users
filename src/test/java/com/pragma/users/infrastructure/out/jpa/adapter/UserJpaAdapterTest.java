package com.pragma.users.infrastructure.out.jpa.adapter;

import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.User;
import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.users.infrastructure.out.jpa.repository.IUserRepository;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserJpaAdapterTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IUserEntityMapper userEntityMapper;

    @InjectMocks
    private UserJpaAdapter userJpaAdapter;

    private User user;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {

        Role role = Role.builder()
                .id(1L)
                .name("OWNER")
                .description("Restaurant owner")
                .build();

        RoleEntity roleEntity = new RoleEntity(
                1L,
                "OWNER",
                "Restaurant owner"
        );

        user = User.builder()
                .name("Carlos")
                .lastName("Perez")
                .documentNumber("1092000000")
                .phoneNumber("+573000000000")
                .birthDate(LocalDate.of(2000, 1, 10))
                .email("test@gmail.com")
                .password("encodedPassword")
                .role(role)
                .build();

        userEntity = new UserEntity(
                null,
                "Carlos",
                "Perez",
                "1092000000",
                "+573000000000",
                LocalDate.of(2000, 1, 10),
                "test@gmail.com",
                "encodedPassword",
                roleEntity
        );
    }

    @Test
    void shouldSaveUser() {

        // Arrange
        when(userEntityMapper.toEntity(user))
                .thenReturn(userEntity);

        // Act
        userJpaAdapter.saveUser(user);

        // Assert
        verify(userEntityMapper).toEntity(user);
        verify(userRepository).save(userEntity);
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {

        // Arrange
        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(true);

        // Act
        boolean result =
                userJpaAdapter.verifyUserByEmail(user.getEmail());

        // Assert
        assertTrue(result);

        verify(userRepository).existsByEmail(user.getEmail());
        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {

        // Arrange
        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(false);

        // Act
        boolean result =
                userJpaAdapter.verifyUserByEmail(user.getEmail());

        // Assert
        assertFalse(result);

        verify(userRepository).existsByEmail(user.getEmail());
        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldThrowExceptionWhenDuplicateEmailOccursDuringSave() {

        // Arrange
        when(userEntityMapper.toEntity(user))
                .thenReturn(userEntity);

        when(userRepository.save(userEntity))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate entry",
                        new SQLException("Duplicate entry", "23000", 1062)
                ));

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(true);

        // Act & Assert
        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userJpaAdapter.saveUser(user)
        );
    }

    @Test
    void shouldPropagateOtherIntegrityViolations() {

        // Arrange
        when(userEntityMapper.toEntity(user))
                .thenReturn(userEntity);

        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Foreign key violation");

        when(userRepository.save(userEntity))
                .thenThrow(exception);

        // Act & Assert
        assertSame(
                exception,
                assertThrows(
                        DataIntegrityViolationException.class,
                        () -> userJpaAdapter.saveUser(user)
                )
        );

        verify(userRepository, never()).existsByEmail(anyString());
    }

    @Test
    void shouldReturnRoleNameFromRepository() {
        // Arrange
        Long userId = 1L;
        when(userRepository.findRoleNameByUserId(userId))
                .thenReturn(Optional.of("OWNER"));

        // Act
        Optional<String> role = userJpaAdapter.findRoleNameByUserId(userId);

        // Assert
        assertEquals(Optional.of("OWNER"), role);
        verify(userRepository).findRoleNameByUserId(userId);
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldReturnEmptyRoleWhenUserDoesNotExist() {
        // Arrange
        Long userId = 2L;
        when(userRepository.findRoleNameByUserId(userId))
                .thenReturn(Optional.empty());

        // Act
        Optional<String> role = userJpaAdapter.findRoleNameByUserId(userId);

        // Assert
        assertEquals(Optional.empty(), role);
        verify(userRepository).findRoleNameByUserId(userId);
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldMapUserFoundByEmail() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(userEntity));
        when(userEntityMapper.toUser(userEntity)).thenReturn(user);

        Optional<User> found = userJpaAdapter.findByEmail(user.getEmail());

        assertEquals(Optional.of(user), found);
        verify(userRepository).findByEmail(user.getEmail());
        verify(userEntityMapper).toUser(userEntity);
    }

    @Test
    void shouldReturnEmptyWhenEmailIsMissing() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        Optional<User> found = userJpaAdapter.findByEmail(user.getEmail());

        assertTrue(found.isEmpty());
        verify(userRepository).findByEmail(user.getEmail());
        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldFindEnabledCustomerPhoneNumber() {

        // Arrange
        String phoneNumber = "+573001234567";

        when(userRepository
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                ))
                .thenReturn(Optional.of(phoneNumber));

        // Act
        Optional<String> result = userJpaAdapter
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                );

        // Assert
        assertEquals(Optional.of(phoneNumber), result);

        verify(userRepository)
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                );

        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldReturnEmptyWhenCustomerPhoneNumberIsNotFound() {

        // Arrange
        when(userRepository
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                ))
                .thenReturn(Optional.empty());

        // Act
        Optional<String> result = userJpaAdapter
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                );

        // Assert
        assertTrue(result.isEmpty());

        verify(userRepository)
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        7L, "CUSTOMER"
                );

        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldReturnEmailByUserIdAndRoleName() {

        // Arrange
        String email = "customer@example.com";

        when(userRepository
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER"))
                .thenReturn(Optional.of(email));

        // Act
        Optional<String> result = userJpaAdapter
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER");

        // Assert
        assertEquals(Optional.of(email), result);

        verify(userRepository)
                .findEmailByUserIdAndRoleName(7L, "CUSTOMER");

        verifyNoInteractions(userEntityMapper);
    }

    @Test
    void shouldReturnEmptyWhenUserEmailIsNotFound() {

        // Arrange
        when(userRepository
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE"))
                .thenReturn(Optional.empty());

        // Act
        Optional<String> result = userJpaAdapter
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE");

        // Assert
        assertTrue(result.isEmpty());

        verify(userRepository)
                .findEmailByUserIdAndRoleName(8L, "EMPLOYEE");

        verifyNoInteractions(userEntityMapper);
    }
}
