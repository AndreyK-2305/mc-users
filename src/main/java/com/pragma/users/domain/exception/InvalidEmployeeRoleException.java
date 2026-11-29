package com.pragma.users.domain.exception;

public class InvalidEmployeeRoleException extends DomainException {
    public InvalidEmployeeRoleException() {
        super("roleId must identify the EMPLOYEE role");
    }
}
