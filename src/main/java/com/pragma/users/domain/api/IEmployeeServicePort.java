package com.pragma.users.domain.api;

import com.pragma.users.domain.model.EmployeeCreationResult;
import com.pragma.users.domain.model.EmployeeOperation;

import java.util.UUID;

public interface IEmployeeServicePort {
    EmployeeCreationResult createEmployee(EmployeeOperation request, long roleId);
    void activateEmployee(UUID operationId, long ownerId, long restaurantId, long employeeId);
}
