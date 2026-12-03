package com.pragma.users.infrastructure.constants;

public final class HttpConstants {

    public static final String SERVICE_TOKEN_HEADER = "X-Service-Token";
    public static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";
    public static final String USER_ID_PATH_VARIABLE = "id";
    public static final String CUSTOMER_ID_PATH_VARIABLE = "customerId";
    public static final String EMPLOYEE_ID_PATH_VARIABLE = "employeeId";
    public static final String MESSAGE_FIELD = "message";
    public static final String ERRORS_FIELD = "errors";
    public static final String UUID_PATTERN = "[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";

    private HttpConstants() {
    }
}
