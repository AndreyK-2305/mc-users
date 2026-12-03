package com.pragma.users.domain.usecase;

import com.pragma.users.domain.model.EmployeeCreationResult;
import com.pragma.users.domain.model.EmployeeOperation;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IEmployeePersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeUseCaseTest {

    @Mock
    private IEmployeePersistencePort employeePersistencePort;
    @Mock
    private IUserPersistencePort userPersistencePort;
    @Mock
    private IRolePersistencePort rolePersistencePort;
    @Mock
    private IPasswordEncodePort passwordEncodePort;

    @InjectMocks
    private EmployeeUseCase useCase;

    @Test
    void shouldResolveEmployeeByRequestedRoleIdAndPersistDisabledAccount() {
        long roleId = 9127L;
        Role role = Role.builder()
                .id(roleId)
                .name("EMPLOYEE")
                .description("Restaurant employee")
                .build();
        String password = UUID.randomUUID().toString();
        String encodedPassword = UUID.randomUUID().toString();
        User request = User.builder()
                .name("Carlos")
                .lastName("Perez")
                .documentNumber("1234")
                .phoneNumber("+571234")
                .email("employee@example.test")
                .password(password)
                .build();
        EmployeeOperation operation = new EmployeeOperation(UUID.randomUUID(), 2L, 3L, request);
        when(rolePersistencePort.findRoleById(roleId)).thenReturn(Optional.of(role));
        when(passwordEncodePort.encode(password)).thenReturn(encodedPassword);
        when(employeePersistencePort.saveEmployeeAndOperation(any())).thenReturn(OptionalLong.of(19L));

        assertEquals(new EmployeeCreationResult(19L, true), useCase.createEmployee(operation, roleId));

        ArgumentCaptor<EmployeeOperation> persisted = ArgumentCaptor.forClass(EmployeeOperation.class);
        verify(employeePersistencePort).saveEmployeeAndOperation(persisted.capture());
        EmployeeOperation saved = persisted.getValue();
        assertEquals(operation.id(), saved.id());
        assertEquals(2L, saved.ownerId());
        assertEquals(3L, saved.restaurantId());
        assertEquals(role, saved.employee().getRole());
        assertFalse(saved.employee().isEnabled());
        assertNull(saved.employee().getBirthDate());
        assertTrue(encodedPassword.equals(saved.employee().getPassword()));
        assertTrue(password.equals(request.getPassword()));
    }
}
