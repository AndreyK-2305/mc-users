package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class InvalidEmployeeRoleException extends DomainException {
    public InvalidEmployeeRoleException() {
        super(DomainErrorMessages.INVALID_EMPLOYEE_ROLE);
    }
}
