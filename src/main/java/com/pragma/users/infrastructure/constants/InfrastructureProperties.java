package com.pragma.users.infrastructure.constants;

public final class InfrastructureProperties {

    public static final String ADMIN_ENABLED_KEY = "bootstrap.admin.enabled";
    public static final String ENABLED_VALUE = "true";
    public static final String ADMIN_EMAIL = "${bootstrap.admin.email}";
    public static final String ADMIN_PASSWORD = "${bootstrap.admin.password}";
    public static final String JWT_PRIVATE_KEY = "${security.jwt.private-key}";
    public static final String JWT_PUBLIC_KEY = "${security.jwt.public-key}";
    public static final String EMPLOYEE_SERVICE_TOKEN = "${internal.service-token:}";
    public static final String CUSTOMER_CONTACT_TOKEN = "${internal.customer-contact-token:}";
    public static final String USER_EMAIL_TOKEN = "${internal.user-email-token:}";
    public static final String API_DESCRIPTION = "${appdescription}";
    public static final String API_VERSION = "${appversion}";

    private InfrastructureProperties() {
    }
}
