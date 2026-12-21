package com.fixflow.identity.constant;

public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String ROLE_PREFIX = "ROLE_";
    public static final String BEARER = "Bearer";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final int BEARER_PREFIX_LENGTH = 7;

    public static final String USER_CANNOT_BE_NULL = "User cannot be null";
    public static final String USER_DETAILS_CANNOT_BE_NULL = "UserDetails cannot be null";
    public static final String USERNAME_CANNOT_BE_BLANK = "User email/username cannot be null or blank";
    public static final String EMAIL_CANNOT_BE_EMPTY = "Email cannot be empty";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String ADMIN_ROLE = "ADMIN";
    public static final String CUSTOMER_ROLE = "CUSTOMER";
    public static final String ADMIN_ROLE_EXPRESSION = "hasRole('ADMIN')";
    public static final String OWNER_OR_ADMIN_EXPRESSION = "hasRole('ADMIN') or #p0 == authentication.principal.id";
}
