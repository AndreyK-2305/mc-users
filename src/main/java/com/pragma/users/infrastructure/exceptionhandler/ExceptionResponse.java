package com.pragma.users.infrastructure.exceptionhandler;

import com.pragma.users.infrastructure.constants.InfrastructureErrorMessages;

public enum ExceptionResponse {
    NO_DATA_FOUND(InfrastructureErrorMessages.NO_DATA_FOUND);

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }
}
