package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class EmployeeOperationNotFoundException extends DomainException {
    public EmployeeOperationNotFoundException() {
        super(DomainErrorMessages.EMPLOYEE_OPERATION_NOT_FOUND);
    }
}
