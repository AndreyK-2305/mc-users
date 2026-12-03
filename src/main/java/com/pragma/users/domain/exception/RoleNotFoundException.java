package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException() {
        super(DomainErrorMessages.ROLE_NOT_FOUND);
    }
}
