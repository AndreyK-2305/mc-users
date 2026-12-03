package com.pragma.users.infrastructure.out.jpa.mapper;

import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.User;
import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityMapperTest {

    private final IRoleEntityMapper roleMapper =
            new IRoleEntityMapperImpl();

    private final IUserEntityMapper userMapper =
            new IUserEntityMapperImpl(roleMapper);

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
                .id(10L)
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
                10L,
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
    void shouldMapUserToEntity() {

        // Act
        UserEntity result = userMapper.toEntity(user);

        // Assert
        assertNotNull(result);
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getName(), result.getName());
        assertEquals(user.getLastName(), result.getLastName());
        assertEquals(user.getDocumentNumber(), result.getDocumentNumber());
        assertEquals(user.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(user.getBirthDate(), result.getBirthDate());
        assertEquals(user.getEmail(), result.getEmail());
        assertEquals(user.getPassword(), result.getPassword());

        // Role mapping
        assertNotNull(result.getRole());
        assertEquals(user.getRole().getId(), result.getRole().getId());
        assertEquals(user.getRole().getName(), result.getRole().getName());
        assertEquals(user.getRole().getDescription(), result.getRole().getDescription());
    }

    @Test
    void shouldMapEntityToUser() {

        // Act
        User result = userMapper.toUser(userEntity);

        // Assert
        assertNotNull(result);
        assertEquals(userEntity.getId(), result.getId());
        assertEquals(userEntity.getName(), result.getName());
        assertEquals(userEntity.getLastName(), result.getLastName());
        assertEquals(userEntity.getDocumentNumber(), result.getDocumentNumber());
        assertEquals(userEntity.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(userEntity.getBirthDate(), result.getBirthDate());
        assertEquals(userEntity.getEmail(), result.getEmail());
        assertEquals(userEntity.getPassword(), result.getPassword());

        // Role mapping
        assertNotNull(result.getRole());
        assertEquals(userEntity.getRole().getId(), result.getRole().getId());
        assertEquals(userEntity.getRole().getName(), result.getRole().getName());
        assertEquals(userEntity.getRole().getDescription(), result.getRole().getDescription());
    }
}
