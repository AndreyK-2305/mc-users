package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class UnderAgeUserException extends RuntimeException {
    public UnderAgeUserException() {
        super(DomainErrorMessages.UNDER_AGE_USER);
    }
}
