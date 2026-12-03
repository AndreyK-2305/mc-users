package com.pragma.users.domain.usecase;

import com.pragma.users.domain.api.IEmployeeServicePort;
import com.pragma.users.domain.constants.UserConstants;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.EmployeeOperationConflictException;
import com.pragma.users.domain.exception.EmployeeOperationNotFoundException;
import com.pragma.users.domain.exception.InvalidEmployeeRoleException;
import com.pragma.users.domain.model.EmployeeCreationResult;
import com.pragma.users.domain.model.EmployeeOperation;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IEmployeePersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.domain.spi.IUserPersistencePort;

import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

public class EmployeeUseCase implements IEmployeeServicePort {

    private final IEmployeePersistencePort employeePersistencePort;
    private final IUserPersistencePort userPersistencePort;
    private final IRolePersistencePort rolePersistencePort;
    private final IPasswordEncodePort passwordEncodePort;

    public EmployeeUseCase(IEmployeePersistencePort employeePersistencePort, IUserPersistencePort userPersistencePort,
                           IRolePersistencePort rolePersistencePort, IPasswordEncodePort passwordEncodePort) {
        this.employeePersistencePort = employeePersistencePort;
        this.userPersistencePort = userPersistencePort;
        this.rolePersistencePort = rolePersistencePort;
        this.passwordEncodePort = passwordEncodePort;
    }

    @Override
    public EmployeeCreationResult createEmployee(EmployeeOperation request, long roleId) {
        Optional<EmployeeOperation> knownOperation = employeePersistencePort.findOperation(request.id());
        if (knownOperation.isPresent()) {
            return replay(request, roleId, knownOperation.get());
        }

        User candidate = request.employee();
        Role role = rolePersistencePort.findRoleById(roleId)
                .filter(found -> UserConstants.EMPLOYEE_ROLE.equals(found.getName()))
                .orElseThrow(InvalidEmployeeRoleException::new);

        if (userPersistencePort.verifyUserByEmail(candidate.getEmail())) {
            return recoverAfterCollision(request, roleId);
        }

        User employee = User.builder()
                .name(candidate.getName())
                .lastName(candidate.getLastName())
                .documentNumber(candidate.getDocumentNumber())
                .phoneNumber(candidate.getPhoneNumber())
                .email(candidate.getEmail())
                .password(passwordEncodePort.encode(candidate.getPassword()))
                .role(role)
                .enabled(false)
                .build();

        OptionalLong saved = employeePersistencePort.saveEmployeeAndOperation(
                new EmployeeOperation(request.id(), request.ownerId(), request.restaurantId(), employee));
        if (saved.isPresent()) {
            return new EmployeeCreationResult(saved.getAsLong(), true);
        }
        return recoverAfterCollision(request, roleId);
    }

    @Override
    public void activateEmployee(UUID operationId, long ownerId, long restaurantId, long employeeId) {
        EmployeeOperation operation = employeePersistencePort.findOperation(operationId)
                .orElseThrow(EmployeeOperationNotFoundException::new);
        if (!matchesAssociation(operation, ownerId, restaurantId) || operation.employee().getId() != employeeId) {
            throw new EmployeeOperationConflictException();
        }
        employeePersistencePort.enableEmployee(employeeId);
    }

    private EmployeeCreationResult recoverAfterCollision(EmployeeOperation request, long roleId) {
        return employeePersistencePort.findOperation(request.id())
                .map(operation -> replay(request, roleId, operation))
                .orElseThrow(EmailAlreadyExistsException::new);
    }

    private EmployeeCreationResult replay(EmployeeOperation request, long roleId, EmployeeOperation operation) {
        User candidate = request.employee();
        User saved = operation.employee();
        if (!matchesAssociation(operation, request.ownerId(), request.restaurantId())
                || saved.getRole().getId() != roleId
                || !saved.getName().equals(candidate.getName())
                || !saved.getLastName().equals(candidate.getLastName())
                || !saved.getDocumentNumber().equals(candidate.getDocumentNumber())
                || !saved.getPhoneNumber().equals(candidate.getPhoneNumber())
                || !saved.getEmail().equals(candidate.getEmail())
                || !passwordEncodePort.matches(candidate.getPassword(), saved.getPassword())) {
            throw new EmployeeOperationConflictException();
        }
        return new EmployeeCreationResult(saved.getId(), false);
    }

    private boolean matchesAssociation(EmployeeOperation operation, long ownerId, long restaurantId) {
        return operation.ownerId() == ownerId && operation.restaurantId() == restaurantId;
    }
}
