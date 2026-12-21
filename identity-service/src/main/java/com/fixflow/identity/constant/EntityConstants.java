package com.fixflow.identity.constant;

public final class EntityConstants {

    private EntityConstants() {
    }

    public static final String USERS_TABLE = "users";
    public static final String ROLES_TABLE = "roles";
    public static final String USER_ROLES_TABLE = "user_roles";

    public static final String FIRST_NAME_COLUMN = "first_name";
    public static final String LAST_NAME_COLUMN = "last_name";
    public static final String EMAIL_COLUMN = "email";
    public static final String PASSWORD_COLUMN = "password";
    public static final String PHONE_NUMBER_COLUMN = "phone_number";
    public static final String ROLE_NAME_COLUMN = "name";
    public static final String USER_ID_COLUMN = "user_id";
    public static final String ROLE_ID_COLUMN = "role_id";
    public static final String CREATED_AT_COLUMN = "created_at";
    public static final String UPDATED_AT_COLUMN = "updated_at";
    public static final String ID_COLUMN = "id";
    public static final int PASSWORD_MAX_LENGTH = 255;
    public static final int ROLE_NAME_MAX_LENGTH = 50;
}
