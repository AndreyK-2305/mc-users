package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class InvalidCustomerIdException extends RuntimeException {

    public InvalidCustomerIdException() {
        super(DomainErrorMessages.INVALID_CUSTOMER_ID);
    }
}
