package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() {
        super(DomainErrorMessages.INVALID_CREDENTIALS);
    }
}
