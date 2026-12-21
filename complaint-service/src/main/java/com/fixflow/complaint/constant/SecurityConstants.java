package com.fixflow.complaint.constant;

import java.util.Set;

public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_TECHNICIAN = "TECHNICIAN";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PREFIX = "ROLE_";

    public static final Set<String> RECOGNIZED_ROLES = Set.of(
            ROLE_CUSTOMER,
            ROLE_TECHNICIAN,
            ROLE_MANAGER,
            ROLE_ADMIN
    );

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ID_FALLBACK = "id";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_AUTHORITIES_FALLBACK = "authorities";

    public static final int MIN_KEY_BYTES = 32;
    public static final String BEARER_PREFIX = "Bearer ";
}
