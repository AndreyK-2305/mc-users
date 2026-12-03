package com.pragma.users.infrastructure.constants;

import com.pragma.users.domain.constants.UserConstants;

public final class SecurityConstants {

    public static final String ADMIN_ROLE = "ADMIN";
    public static final String ROLE_AUTHORITY_PREFIX = "ROLE_";
    public static final String OWNER_AUTHORITY = ROLE_AUTHORITY_PREFIX + UserConstants.OWNER_ROLE;
    public static final String SHA_256 = "SHA-256";
    public static final int CUSTOMER_CONTACT_FILTER_ORDER = 1;
    public static final int USER_EMAIL_FILTER_ORDER = 2;
    public static final int DEFAULT_FILTER_ORDER = 3;

    private SecurityConstants() {
    }
}
