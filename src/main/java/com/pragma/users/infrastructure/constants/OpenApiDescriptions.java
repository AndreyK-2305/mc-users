package com.pragma.users.infrastructure.constants;

public final class OpenApiDescriptions {

    public static final String AUTH_TAG = "Authentication";
    public static final String LOGIN_SUMMARY = "Authenticate user and generate JWT";
    public static final String AUTHENTICATION_SUCCESSFUL = "Authentication successful";
    public static final String INVALID_REQUEST = "Invalid request";
    public static final String EMPLOYEE_OPERATIONS_TAG = "Internal employee operations";
    public static final String CREATE_EMPLOYEE_SUMMARY =
            "Create a disabled employee or recover an existing operation";
    public static final String EMPLOYEE_CREATED = "Employee created and disabled";
    public static final String EMPLOYEE_ALREADY_CREATED = "Matching operation already created the employee";
    public static final String INVALID_EMPLOYEE_REQUEST = "Invalid header, body, or EMPLOYEE role ID";
    public static final String INVALID_BEARER_TOKEN = "Bearer token is missing or invalid";
    public static final String EMPLOYEE_AUTHORIZATION_REQUIRED = "OWNER role and service credential are required";
    public static final String EMPLOYEE_CREATION_CONFLICT =
            "The email or operation key conflicts with an existing request";
    public static final String ACTIVATE_EMPLOYEE_SUMMARY = "Enable the employee after restaurant association";
    public static final String EMPLOYEE_ENABLED = "Employee enabled or already enabled by this operation";
    public static final String INVALID_ACTIVATION_REQUEST = "Invalid header, employee ID, or restaurant ID";
    public static final String EMPLOYEE_ACTIVATION_CONFLICT =
            "Employee, owner, or restaurant does not match the operation";
    public static final String CUSTOMER_CONTACT_TAG = "Internal Customers";
    public static final String CUSTOMER_CONTACT_TAG_DESCRIPTION = "Internal customer information operations";
    public static final String CUSTOMER_CONTACT_SUMMARY = "Retrieve customer contact information";
    public static final String CUSTOMER_CONTACT_RETRIEVED = "Customer contact retrieved";
    public static final String INVALID_CUSTOMER_ID = "Invalid customer ID";
    public static final String MISSING_OR_INVALID_SERVICE_CREDENTIAL = "Missing or invalid service credential";
    public static final String ENABLED_CUSTOMER_NOT_FOUND = "Enabled customer not found";
    public static final String CUSTOMER_ID = "Customer ID";
    public static final String USER_EMAIL_TAG = "Internal User Emails";
    public static final String USER_EMAIL_TAG_DESCRIPTION = "Internal email lookups for order traceability";
    public static final String EMAIL_RETRIEVED = "Email retrieved";
    public static final String INVALID_USER_ID = "Invalid user ID";
    public static final String INVALID_SERVICE_CREDENTIAL = "Invalid service credential";
    public static final String CUSTOMER_EMAIL_SUMMARY = "Retrieve customer email";
    public static final String EMPLOYEE_EMAIL_SUMMARY = "Retrieve employee email";
    public static final String USERS_TAG = "Users";
    public static final String USERS_TAG_DESCRIPTION = "User management operations";
    public static final String CREATE_OWNER_SUMMARY = "Create a restaurant owner";
    public static final String CREATE_OWNER_DESCRIPTION = "Registers an adult user with the OWNER role";
    public static final String OWNER_CREATED = "Owner created successfully";
    public static final String INVALID_OWNER_REQUEST = "Invalid request or underage user";
    public static final String ADMIN_ROLE_REQUIRED = "The authenticated user does not have the ADMIN role";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String INTERNAL_SERVER_ERROR = "Internal server error";
    public static final String CREATE_CUSTOMER_SUMMARY = "Register a customer";
    public static final String CREATE_CUSTOMER_DESCRIPTION = "Public registration for the CUSTOMER role";
    public static final String CUSTOMER_CREATED = "Customer created successfully";
    public static final String INVALID_CUSTOMER_REQUEST = "Invalid request or roleId does not identify CUSTOMER";
    public static final String USER_ROLE_SUMMARY = "Retrieve a user's role";
    public static final String USER_ROLE_RETRIEVED = "User role retrieved successfully";
    public static final String INVALID_USER_IDENTIFIER_FORMAT = "Invalid user identifier format";

    public static final String CUSTOMER_CONTACT_DESCRIPTION = """
            Internal endpoint for service-to-service
            communication. Returns the registered phone
            number of an enabled CUSTOMER account.
            """;

    private OpenApiDescriptions() {
    }
}
