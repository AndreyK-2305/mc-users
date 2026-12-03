package com.pragma.users.infrastructure.exceptionhandler;

import com.pragma.users.domain.exception.*;
import com.pragma.users.infrastructure.constants.HttpConstants;
import com.pragma.users.infrastructure.constants.InfrastructureErrorMessages;
import com.pragma.users.infrastructure.exception.NoDataFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentialsException(
            InvalidCredentialsException exception
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(NoDataFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoDataFoundException(
            NoDataFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        HttpConstants.MESSAGE_FIELD,
                        ExceptionResponse.NO_DATA_FOUND.getMessage()
                ));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFoundException(
            UserNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(UnderAgeUserException.class)
    public ResponseEntity<Map<String, String>> handleUnderAgeUserException(
            UnderAgeUserException exception
    ) {
        return ResponseEntity.badRequest()
                .body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler({EmailAlreadyExistsException.class, EmployeeOperationConflictException.class})
    public ResponseEntity<Map<String, String>> handleConflict(
            RuntimeException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(EmployeeOperationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEmployeeOperationNotFoundException(
            EmployeeOperationNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(InvalidEmployeeRoleException.class)
    public ResponseEntity<Map<String, String>> handleInvalidEmployeeRoleException(
            InvalidEmployeeRoleException exception
    ) {
        return ResponseEntity.badRequest().body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(InvalidCustomerRoleException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCustomerRoleException(
            InvalidCustomerRoleException exception
    ) {
        return ResponseEntity.badRequest().body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRoleNotFoundException(
            RoleNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(HttpConstants.MESSAGE_FIELD, InfrastructureErrorMessages.INTERNAL_ROLE_CONFIGURATION_ERROR));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        return ResponseEntity.badRequest()
                .body(Map.of(
                        HttpConstants.MESSAGE_FIELD, InfrastructureErrorMessages.VALIDATION_FAILED,
                        HttpConstants.ERRORS_FIELD, errors
                ));
    }

    @ExceptionHandler({
            InvalidCustomerIdException.class,
            InvalidEmployeeIdException.class
    })
    public ResponseEntity<Map<String, String>> handleInvalidUserId(
            RuntimeException exception
    ) {
        return ResponseEntity.badRequest()
                .body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }
}
