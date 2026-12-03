package com.pragma.users.infrastructure.constants;

public final class EndpointPaths {

    public static final String AUTH = "/auth";
    public static final String LOGIN = "/login";
    public static final String AUTH_LOGIN = AUTH + LOGIN;
    public static final String USERS = "/users";
    public static final String OWNERS = "/owners";
    public static final String CREATE_OWNER = USERS + OWNERS;
    public static final String CUSTOMERS = "/customers";
    public static final String CREATE_CUSTOMER = USERS + CUSTOMERS;
    public static final String USER_ROLE = "/{id}/role";
    public static final String USER_ROLE_MATCHER = USERS + "/*/role";
    public static final String INTERNAL = "/internal";
    public static final String INTERNAL_CUSTOMERS = INTERNAL + CUSTOMERS;
    public static final String CUSTOMER_CONTACT = "/{customerId}/contact";
    public static final String CUSTOMER_CONTACT_MATCHER = INTERNAL_CUSTOMERS + "/*/contact";
    public static final String CUSTOMER_EMAIL = CUSTOMERS + "/{customerId}/email";
    public static final String CUSTOMER_EMAIL_MATCHER = INTERNAL_CUSTOMERS + "/*/email";
    public static final String INTERNAL_EMPLOYEES = INTERNAL + "/employees";
    public static final String EMPLOYEE_EMAIL = "/employees/{employeeId}/email";
    public static final String EMPLOYEE_EMAIL_MATCHER = INTERNAL_EMPLOYEES + "/*/email";
    public static final String ACTIVATE_EMPLOYEE = "/{employeeId}/activate";
    public static final String INTERNAL_ACTIVATE_EMPLOYEE = INTERNAL_EMPLOYEES + ACTIVATE_EMPLOYEE;
    public static final String ACTIVATE_EMPLOYEE_MATCHER = INTERNAL_EMPLOYEES + "/*/activate";
    public static final String SWAGGER_UI_ASSETS = "/swagger-ui/**";
    public static final String SWAGGER_UI_PAGE = "/swagger-ui.html";
    public static final String API_DOCS = "/v3/api-docs/**";

    private EndpointPaths() {
    }
}
