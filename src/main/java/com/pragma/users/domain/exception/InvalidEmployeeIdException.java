package com.pragma.users.domain.exception;

public class InvalidEmployeeIdException extends RuntimeException {

    public InvalidEmployeeIdException() {
        super("Employee ID must be positive");
    }
}