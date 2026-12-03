package com.pragma.users.domain.exception;

import com.pragma.users.domain.constants.DomainErrorMessages;

public class EmailAlreadyExistsException extends RuntimeException{
    public  EmailAlreadyExistsException(){
        super(DomainErrorMessages.EMAIL_ALREADY_EXISTS);
    }

}
