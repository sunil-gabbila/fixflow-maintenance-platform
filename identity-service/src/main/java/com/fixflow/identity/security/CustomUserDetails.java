package com.fixflow.identity.security;

import com.fixflow.identity.constant.SecurityConstants;
import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Custom implementation of Spring Security's UserDetails.
 * Extracts the data needed for authentication and authorization from the application's
 * User entity at construction time, without retaining a reference to the mutable JPA entity.
 */
public class CustomUserDetails implements UserDetails, CredentialsContainer {

    private final Long id;
    private final String username;
    private String password;
    private final Collection<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        Objects.requireNonNull(user, SecurityConstants.USER_CANNOT_BE_NULL);
        this.id = user.getId();
        this.username = user.getEmail();
        this.password = user.getPassword();
        this.authorities = mapAuthorities(user.getRoles());
    }

    /**
     * Converts the user's assigned roles into an immutable collection of
     * Spring Security GrantedAuthority objects, each prefixed with "ROLE_".
     */
    private static Collection<GrantedAuthority> mapAuthorities(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return Collections.emptySet();
        }

        return roles.stream()
                .filter(role -> role != null && role.getName() != null)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + role.getName().name()))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Exposes the database identifier of the user for ownership-based authorization.
     *
     * @return User ID
     */
    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Returns the BCrypt password hash, or null after credentials have been erased.
     *
     * @return BCrypt password hash or null
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Uses the user's unique email as the username for Spring Security.
     *
     * @return user's email address
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Erases the password stored in this principal.
     * Called automatically by Spring Security's ProviderManager after successful authentication.
     * This does not affect the original JPA User entity.
     */
    @Override
    public void eraseCredentials() {
        this.password = null;
    }

    /**
     * String representation omitting sensitive fields such as password and username/email.
     */
    @Override
    public String toString() {
        return "CustomUserDetails{" +
                "id=" + id +
                ", authorities=" + authorities +
                '}';
    }
}
