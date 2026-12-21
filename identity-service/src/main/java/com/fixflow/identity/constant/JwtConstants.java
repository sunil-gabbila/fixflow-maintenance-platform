package com.fixflow.identity.constant;

public final class JwtConstants {

    private JwtConstants() {
    }

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_ID = "id";
    public static final String CLAIM_AUTHORITIES = "authorities";
    public static final int MIN_KEY_BYTES = 32;
    public static final long DEFAULT_EXPIRATION_MILLIS = 86400000L;

    public static final String EXPIRATION_PROPERTY = "${jwt.expiration:86400000}";
    public static final String SECRET_PROPERTY = "${jwt.secret}";

    public static final String EXPIRATION_INVALID = "JWT expiration duration must be greater than zero";
    public static final String SECRET_EMPTY = "JWT secret cannot be null or empty";
    public static final String SECRET_INVALID_BASE64 = "JWT secret must be a valid Base64-encoded string";
    public static final String SECRET_TOO_SHORT = "JWT secret key must be at least 256 bits (32 bytes) for HS256 algorithm";
    public static final String USER_ID_PARSE_FAILED = "Failed to parse userId claim as Long: invalid numeric format";
    public static final String EXPIRATION_CHECK_FAILED = "Token expiration check failed";
    public static final String USER_DETAILS_VALIDATION_FAILED = "Token validation against UserDetails failed";
    public static final String TOKEN_NULL_OR_EMPTY = "JWT validation failed: token is null or empty";
    public static final String TOKEN_EXPIRED = "JWT validation failed: token has expired";
    public static final String TOKEN_MALFORMED = "JWT validation failed: token is malformed";
    public static final String SIGNATURE_INVALID = "JWT validation failed: signature validation failed";
    public static final String TOKEN_UNSUPPORTED = "JWT validation failed: unsupported token";
    public static final String TOKEN_ARGUMENT_INVALID = "JWT validation failed: token argument is invalid";
    public static final String TOKEN_INVALID = "JWT validation failed: invalid token";
}
