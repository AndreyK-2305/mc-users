package com.pragma.users.infrastructure.constants;

public final class PersistenceConstants {

    public static final String USERS_TABLE = "users";
    public static final String ROLES_TABLE = "roles";
    public static final String EMPLOYEE_OPERATIONS_TABLE = "employee_creation_operations";
    public static final String LAST_NAME_COLUMN = "last_name";
    public static final String DOCUMENT_NUMBER_COLUMN = "document_number";
    public static final String PHONE_NUMBER_COLUMN = "phone_number";
    public static final String BIRTH_DATE_COLUMN = "birth_date";
    public static final String ROLE_ID_COLUMN = "role_id";
    public static final String OPERATION_ID_COLUMN = "operation_id";
    public static final String OWNER_ID_COLUMN = "owner_id";
    public static final String RESTAURANT_ID_COLUMN = "restaurant_id";
    public static final String EMPLOYEE_ID_COLUMN = "employee_id";
    public static final String ROLE_ATTRIBUTE = "role";
    public static final String EMPLOYEE_ATTRIBUTE = "employee";
    public static final String EMPLOYEE_ROLE_ATTRIBUTE = EMPLOYEE_ATTRIBUTE + "." + ROLE_ATTRIBUTE;
    public static final String USER_ID_PARAMETER = "userId";
    public static final String ID_PARAMETER = "id";
    public static final String ROLE_NAME_PARAMETER = "roleName";
    public static final int OPERATION_ID_LENGTH = 36;
    public static final int PHONE_NUMBER_COLUMN_LENGTH = 13;
    public static final int MYSQL_DUPLICATE_KEY = 1062;

    private PersistenceConstants() {
    }
}
