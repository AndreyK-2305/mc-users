package com.pragma.users.domain.exception;

public class InvalidCustomerRoleException extends DomainException {
    public InvalidCustomerRoleException() {
        super("roleId must identify the CUSTOMER role");
    }
}
