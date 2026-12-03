package com.pragma.users.application.validation;

import com.pragma.users.application.constants.ApplicationErrorMessages;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = BcryptPasswordLengthValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface BcryptPasswordLength {

    String message() default ApplicationErrorMessages.PASSWORD_TOO_LONG;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
