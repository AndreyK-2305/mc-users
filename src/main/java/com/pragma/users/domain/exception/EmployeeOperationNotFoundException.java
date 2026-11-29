package com.pragma.users.domain.exception;

public class EmployeeOperationNotFoundException extends DomainException {
    public EmployeeOperationNotFoundException() {
        super("Employee operation not found");
    }
}
