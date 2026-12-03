package com.pragma.users.application.constants;

public final class ValidationConstants {

    public static final int MAX_TEXT_LENGTH = 255;
    public static final int MAX_PHONE_NUMBER_LENGTH = 13;
    public static final int BCRYPT_MAX_PASSWORD_BYTES = 72;
    public static final String DOCUMENT_NUMBER_PATTERN = "^\\d+$";
    public static final String PHONE_NUMBER_PATTERN = "^\\+?\\d+$";

    private ValidationConstants() {
    }
}
