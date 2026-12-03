package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class EmployeeOperationConflictException extends DomainException {
    public EmployeeOperationConflictException() {
        super(DomainErrorMessages.EMPLOYEE_OPERATION_CONFLICT);
    }
}
