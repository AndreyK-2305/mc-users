package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class InvalidEmployeeIdException extends RuntimeException {

    public InvalidEmployeeIdException() {
        super(DomainErrorMessages.INVALID_EMPLOYEE_ID);
    }
}
