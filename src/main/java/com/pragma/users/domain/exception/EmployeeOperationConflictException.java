package com.pragma.users.domain.exception;

public class EmployeeOperationConflictException extends DomainException {
    public EmployeeOperationConflictException() {
        super("Employee operation does not match the recorded request");
    }
}
