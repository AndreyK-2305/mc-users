package com.pragma.users.domain.exception;

public class EmailAlreadyExistsException extends RuntimeException{
    public  EmailAlreadyExistsException(){
        super("Email already exist");
    }

}
