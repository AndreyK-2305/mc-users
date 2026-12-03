package com.pragma.users.application.constants;

public final class ApplicationErrorMessages {

    public static final String NAME_REQUIRED = "Name is required";
    public static final String LAST_NAME_REQUIRED = "Last name is required";
    public static final String DOCUMENT_NUMBER_REQUIRED = "Document number is required";
    public static final String DOCUMENT_NUMBER_DIGITS_ONLY = "Document number must contain only digits";
    public static final String PHONE_NUMBER_REQUIRED = "Phone number is required";
    public static final String PHONE_NUMBER_TOO_LONG =
            "Phone number must not exceed " + ValidationConstants.MAX_PHONE_NUMBER_LENGTH + " characters";
    public static final String INVALID_PHONE_NUMBER_FORMAT = "Invalid phone number format";
    public static final String BIRTH_DATE_REQUIRED = "Birth date is required";
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String INVALID_EMAIL_FORMAT = "Invalid email format";
    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final String PASSWORD_TOO_LONG =
            "Password must not exceed " + ValidationConstants.BCRYPT_MAX_PASSWORD_BYTES + " UTF-8 bytes";
    public static final String ROLE_ID_MUST_BE_INTEGER = "roleId must be an integer";
    public static final String OWNER_ID_MUST_COME_FROM_TOKEN = "ownerId must come from the authenticated token";

    private ApplicationErrorMessages() {
    }
}
