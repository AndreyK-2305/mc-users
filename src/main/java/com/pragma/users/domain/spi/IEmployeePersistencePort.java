package com.pragma.users.domain.spi;

import com.pragma.users.domain.model.EmployeeOperation;

import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

public interface IEmployeePersistencePort {
    Optional<EmployeeOperation> findOperation(UUID operationId);

    // An empty result means a unique-key collision. The writes have already been rolled back.
    OptionalLong saveEmployeeAndOperation(EmployeeOperation operation);

    void enableEmployee(long employeeId);
}
