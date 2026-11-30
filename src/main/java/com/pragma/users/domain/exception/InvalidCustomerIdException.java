package com.pragma.users.domain.exception;

public class InvalidCustomerIdException extends RuntimeException {

    public InvalidCustomerIdException() {
        super("Customer ID must be positive");
    }
}