package com.fixflow.complaint.security;

import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.GrantedAuthority;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable authenticated user principal populated from a verified Identity Service JWT.
 */
public final class AuthenticatedUser implements AuthenticatedPrincipal, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final String email;
    private final Set<GrantedAuthority> authorities;

    public AuthenticatedUser(
            Long userId,
            String email,
            Collection<? extends GrantedAuthority> authorities
    ) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Authenticated user ID must be a positive number");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Authenticated user email must not be blank");
        }

        this.userId = userId;
        this.email = email.trim();
        this.authorities = toImmutableAuthorities(authorities);
    }

    private static Set<GrantedAuthority> toImmutableAuthorities(
            Collection<? extends GrantedAuthority> source
    ) {
        if (source == null || source.isEmpty()) {
            return Collections.emptySet();
        }
        Set<GrantedAuthority> copy = new LinkedHashSet<>();
        for (GrantedAuthority authority : source) {
            if (authority != null) {
                copy.add(authority);
            }
        }
        return Collections.unmodifiableSet(copy);
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public Collection<GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getName() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuthenticatedUser that)) {
            return false;
        }
        return Objects.equals(userId, that.userId)
                && Objects.equals(email, that.email)
                && Objects.equals(authorities, that.authorities);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, email, authorities);
    }

    @Override
    public String toString() {
        return "AuthenticatedUser{" +
                "userId=" + userId +
                ", authorities=" + authorities +
                '}';
    }
}
