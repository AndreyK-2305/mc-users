package com.pragma.users.infrastructure.out.jpa.mapper;

import com.pragma.users.domain.model.Role;
import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleEntityMapperTest {

    private final IRoleEntityMapper mapper =
            new IRoleEntityMapperImpl();

    private Role role;
    private RoleEntity roleEntity;

    @BeforeEach
    void setUp() {
        role = Role.builder()
                .id(1L)
                .name("OWNER")
                .description("Restaurant owner")
                .build();

        roleEntity = new RoleEntity(
                1L,
                "OWNER",
                "Restaurant owner"
        );
    }

    @Test
    void shouldMapRoleToEntity() {

        // Act
        RoleEntity result = mapper.toEntity(role);

        // Assert
        assertNotNull(result);
        assertEquals(role.getId(), result.getId());
        assertEquals(role.getName(), result.getName());
        assertEquals(role.getDescription(), result.getDescription());
    }

    @Test
    void shouldMapEntityToRole() {

        // Act
        Role result = mapper.toRole(roleEntity);

        // Assert
        assertNotNull(result);
        assertEquals(roleEntity.getId(), result.getId());
        assertEquals(roleEntity.getName(), result.getName());
        assertEquals(roleEntity.getDescription(), result.getDescription());
    }
}
