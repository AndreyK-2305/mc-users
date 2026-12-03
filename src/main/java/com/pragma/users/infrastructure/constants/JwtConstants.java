package com.pragma.users.infrastructure.constants;

import com.pragma.users.domain.constants.UserConstants;

import java.util.Set;

public final class JwtConstants {

    public static final String ISSUER = "mc-users";
    public static final String AUDIENCE = "food-court";
    public static final String TYPE = "JWT";
    public static final String ROLE_CLAIM = "role";
    public static final long LIFETIME_SECONDS = 1800L;
    public static final Set<String> ALLOWED_ROLES = Set.of(
            SecurityConstants.ADMIN_ROLE,
            UserConstants.OWNER_ROLE,
            UserConstants.EMPLOYEE_ROLE,
            UserConstants.CUSTOMER_ROLE
    );

    private JwtConstants() {
    }
}
