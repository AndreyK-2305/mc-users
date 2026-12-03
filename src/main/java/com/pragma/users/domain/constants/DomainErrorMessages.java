package com.pragma.users.domain.constants;

public final class DomainErrorMessages {

    public static final String EMAIL_ALREADY_EXISTS = "Email already exist";
    public static final String EMPLOYEE_OPERATION_CONFLICT = "Employee operation does not match the recorded request";
    public static final String EMPLOYEE_OPERATION_NOT_FOUND = "Employee operation not found";
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String INVALID_CUSTOMER_ID = "Customer ID must be positive";
    public static final String INVALID_CUSTOMER_ROLE = "roleId must identify the " + UserConstants.CUSTOMER_ROLE + " role";
    public static final String INVALID_EMPLOYEE_ID = "Employee ID must be positive";
    public static final String INVALID_EMPLOYEE_ROLE = "roleId must identify the " + UserConstants.EMPLOYEE_ROLE + " role";
    public static final String ROLE_NOT_FOUND = "Role not found";
    public static final String UNDER_AGE_USER = "You do not meet the age requirement.";
    public static final String USER_NOT_FOUND = "User not found";

    private DomainErrorMessages() {
    }
}
