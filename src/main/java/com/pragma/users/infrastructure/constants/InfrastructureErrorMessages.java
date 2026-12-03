package com.pragma.users.infrastructure.constants;

public final class InfrastructureErrorMessages {

    public static final String NO_DATA_FOUND = "No data found for the requested petition";
    public static final String INTERNAL_ROLE_CONFIGURATION_ERROR = "Internal role configuration error";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String SHA_256_UNAVAILABLE = SecurityConstants.SHA_256 + " is unavailable";
    public static final String ADMIN_EMAIL_REQUIRED = "Administrator email is required";
    public static final String ADMIN_EMAIL_BELONGS_TO_ANOTHER_ROLE = "Administrator email belongs to another role";
    public static final String INVALID_ADMIN_PASSWORD_LENGTH = "Invalid administrator password length";
    public static final String ADMIN_ROLE_NOT_FOUND = SecurityConstants.ADMIN_ROLE + " role not found";

    private InfrastructureErrorMessages() {
    }
}
