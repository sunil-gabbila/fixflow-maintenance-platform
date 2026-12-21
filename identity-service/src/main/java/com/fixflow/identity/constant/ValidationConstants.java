package com.fixflow.identity.constant;

public final class ValidationConstants {

    private ValidationConstants() {
    }

    public static final int FIRST_NAME_MIN_LENGTH = 2;
    public static final int FIRST_NAME_MAX_LENGTH = 50;
    public static final int LAST_NAME_MIN_LENGTH = 1;
    public static final int LAST_NAME_MAX_LENGTH = 50;
    public static final int EMAIL_MAX_LENGTH = 100;
    public static final int PASSWORD_MIN_LENGTH = 6;
    public static final int PASSWORD_MAX_LENGTH = 100;
    public static final int PHONE_NUMBER_MAX_LENGTH = 20;

    public static final String PHONE_PATTERN = "^$|^\\+?[0-9]{10,15}$";

    public static final String FIRST_NAME_REQUIRED = "First name is required";
    public static final String FIRST_NAME_SIZE = "First name must be between 2 and 50 characters";
    public static final String LAST_NAME_REQUIRED = "Last name is required";
    public static final String LAST_NAME_SIZE = "Last name must be between 1 and 50 characters";
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String EMAIL_INVALID = "Email should be valid";
    public static final String EMAIL_MAX_SIZE = "Email must not exceed 100 characters";
    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final String PASSWORD_MIN_SIZE = "Password must be at least 6 characters";
    public static final String PHONE_INVALID = "Phone number must be a valid number between 10 and 15 digits";
}
