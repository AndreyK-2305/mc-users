package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class InvalidCustomerRoleException extends DomainException {
    public InvalidCustomerRoleException() {
        super(DomainErrorMessages.INVALID_CUSTOMER_ROLE);
    }
}
