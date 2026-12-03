package com.pragma.users.infrastructure.out.jpa.adapter;

import com.pragma.users.domain.model.Role;
import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.mapper.IRoleEntityMapper;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleJpaAdapterTest {

    @Mock
    private IRoleRepository roleRepository;

    @Mock
    private IRoleEntityMapper roleEntityMapper;

    @InjectMocks
    private RoleJpaAdapter roleJpaAdapter;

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
    void shouldReturnRoleWhenRoleExists() {

        // Arrange
        when(roleRepository.findByName("OWNER"))
                .thenReturn(Optional.of(roleEntity));

        when(roleEntityMapper.toRole(roleEntity))
                .thenReturn(role);

        // Act
        Optional<Role> result =
                roleJpaAdapter.findRoleByName("OWNER");

        // Assert
        assertTrue(result.isPresent());
        assertEquals(role, result.get());

        verify(roleRepository).findByName("OWNER");
        verify(roleEntityMapper).toRole(roleEntity);
    }

    @Test
    void shouldReturnEmptyWhenRoleDoesNotExist() {

        // Arrange
        when(roleRepository.findByName("OWNER"))
                .thenReturn(Optional.empty());

        // Act
        Optional<Role> result =
                roleJpaAdapter.findRoleByName("OWNER");

        // Assert
        assertTrue(result.isEmpty());

        verify(roleRepository).findByName("OWNER");
        verifyNoInteractions(roleEntityMapper);
    }
}
