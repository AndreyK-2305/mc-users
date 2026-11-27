package com.pragma.users.domain.exception;

public class UnderAgeUserException extends RuntimeException {
    public UnderAgeUserException() {
        super("You do not meet the age requirement.");
    }
}
