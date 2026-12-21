package com.fixflow.identity.constant;

public final class ErrorConstants {

    private ErrorConstants() {
    }

    public static final String USER_RESOURCE = "User";
    public static final String ID_FIELD = "id";
    public static final String EMAIL_ALREADY_REGISTERED = "Email '%s' is already registered";
    public static final String EMAIL_ALREADY_IN_USE = "Email '%s' is already in use by another account";
    public static final String DUPLICATE_RESOURCE_FORMAT = "%s already exists with %s: '%s'";
    public static final String RESOURCE_NOT_FOUND_FORMAT = "%s not found with %s: '%s'";
}
