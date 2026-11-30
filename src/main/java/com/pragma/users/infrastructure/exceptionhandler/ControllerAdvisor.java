package com.pragma.users.infrastructure.exceptionhandler;

import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.EmployeeOperationConflictException;
import com.pragma.users.domain.exception.EmployeeOperationNotFoundException;
import com.pragma.users.domain.exception.InvalidEmployeeRoleException;
import com.pragma.users.domain.exception.InvalidCustomerRoleException;
import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.infrastructure.exception.NoDataFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.pragma.users.domain.exception.InvalidCustomerIdException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ControllerAdvisor {

    private static final String MESSAGE = "message";

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentialsException(
            InvalidCredentialsException exception
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler(NoDataFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoDataFoundException(
            NoDataFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        MESSAGE,
                        ExceptionResponse.NO_DATA_FOUND.getMessage()
                ));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFoundException(
            UserNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler(UnderAgeUserException.class)
    public ResponseEntity<Map<String, String>> handleUnderAgeUserException(
            UnderAgeUserException exception
    ) {
        return ResponseEntity.badRequest()
                .body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler({EmailAlreadyExistsException.class, EmployeeOperationConflictException.class})
    public ResponseEntity<Map<String, String>> handleConflict(
            RuntimeException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler(EmployeeOperationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEmployeeOperationNotFoundException(
            EmployeeOperationNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler(InvalidEmployeeRoleException.class)
    public ResponseEntity<Map<String, String>> handleInvalidEmployeeRoleException(
            InvalidEmployeeRoleException exception
    ) {
        return ResponseEntity.badRequest().body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler(InvalidCustomerRoleException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCustomerRoleException(
            InvalidCustomerRoleException exception
    ) {
        return ResponseEntity.badRequest().body(Map.of(MESSAGE, exception.getMessage()));
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRoleNotFoundException(
            RoleNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(MESSAGE, "Internal role configuration error"));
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
                        MESSAGE, "Validation failed",
                        "errors", errors
                ));
    }

    @ExceptionHandler(InvalidCustomerIdException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCustomerId(
            InvalidCustomerIdException exception
    ) {
        return ResponseEntity.badRequest()
                .body(Map.of(MESSAGE, exception.getMessage()));
    }
}
