package com.pragma.users.application.constants;

import com.pragma.users.domain.constants.UserConstants;

public final class RequestSchemaConstants {

    public static final String INTEGER_TYPE = "integer";
    public static final String INT64_FORMAT = "int64";
    public static final String POSITIVE_ID_MINIMUM = "1";
    public static final String CUSTOMER_ROLE_ID_DESCRIPTION = "ID of the " + UserConstants.CUSTOMER_ROLE + " role";
    public static final String PASSWORD_LENGTH_DESCRIPTION =
            "At most " + ValidationConstants.BCRYPT_MAX_PASSWORD_BYTES + " UTF-8 bytes";

    private RequestSchemaConstants() {
    }
}
