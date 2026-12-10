package com.fixflow.complaint.security;

/**
 * Abstraction for accessing the currently authenticated user's identity and roles.
 *
 * <p>Concrete implementation is deferred until the complaint-service JWT authentication
 * filter and principal representation are established, matching Identity Service token
 * claims (such as {@code userId} and {@code roles}).</p>
 */
public interface AuthenticatedUserProvider {

    /**
     * Returns the authenticated user's ID from the active security context.
     *
     * @return current user ID, or {@code null} if unavailable
     */
    Long getCurrentUserId();

    /**
     * Checks whether the currently authenticated user possesses any of the given roles.
     *
     * <p>Callers pass unprefixed role names (such as {@code CUSTOMER}, {@code TECHNICIAN},
     * {@code MANAGER}, or {@code ADMIN}). Implementations must normalize and correctly
     * recognize both unprefixed role values (e.g., JWT {@code roles} claims) and Spring
     * Security authorities or JWT role values prefixed with {@code ROLE_} (e.g.,
     * {@code ROLE_CUSTOMER}).</p>
     *
     * @param roles unprefixed role names to check
     * @return {@code true} if the authenticated user holds at least one of the specified roles
     */
    boolean hasAnyRole(String... roles);
}
