package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.EmployeeRequestDto;
import com.pragma.users.application.mapper.IEmployeeRequestMapper;
import com.pragma.users.domain.api.IEmployeeServicePort;
import com.pragma.users.domain.model.EmployeeCreationResult;
import com.pragma.users.domain.model.EmployeeOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeHandler {

    private final IEmployeeServicePort employeeServicePort;
    private final IEmployeeRequestMapper employeeRequestMapper;

    public EmployeeCreationResult createEmployee(UUID operationId, long ownerId, EmployeeRequestDto request) {
        EmployeeOperation operation = new EmployeeOperation(operationId, ownerId, request.getRestaurantId(),
                employeeRequestMapper.toUser(request));
        return employeeServicePort.createEmployee(operation, request.getRoleId());
    }

    public void activateEmployee(UUID operationId, long ownerId, long restaurantId, long employeeId) {
        employeeServicePort.activateEmployee(operationId, ownerId, restaurantId, employeeId);
    }
}
