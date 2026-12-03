package com.pragma.users.infrastructure.constants;

import java.time.LocalDate;

public final class BootstrapConstants {

    public static final int ROLE_INITIALIZER_ORDER = 1;
    public static final int ADMIN_INITIALIZER_ORDER = 2;
    public static final int MIN_ADMIN_PASSWORD_LENGTH = 12;
    public static final String ADMIN_NAME = "System";
    public static final String ADMIN_LAST_NAME = "Administrator";
    public static final String ADMIN_DOCUMENT_NUMBER = "0";
    public static final String ADMIN_PHONE_NUMBER = "0";
    public static final LocalDate ADMIN_BIRTH_DATE = LocalDate.of(2000, 1, 1);
    public static final String ADMIN_ROLE_DESCRIPTION = "System administrator";
    public static final String OWNER_ROLE_DESCRIPTION = "Restaurant owner";
    public static final String EMPLOYEE_ROLE_DESCRIPTION = "Restaurant employee";
    public static final String CUSTOMER_ROLE_DESCRIPTION = "Restaurant customer";

    private BootstrapConstants() {
    }
}
