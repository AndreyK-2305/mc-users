package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() {
        super(DomainErrorMessages.USER_NOT_FOUND);
    }
}
