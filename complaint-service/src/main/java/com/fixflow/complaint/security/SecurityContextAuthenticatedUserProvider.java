package com.fixflow.complaint.security;

import com.fixflow.complaint.constant.SecurityConstants;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * {@link AuthenticatedUserProvider} implementation backed by Spring Security's
 * {@link SecurityContextHolder} and {@link AuthenticatedUser} principal.
 */
@Component
public class SecurityContextAuthenticatedUserProvider implements AuthenticatedUserProvider {

    @Override
    public Long getCurrentUserId() {
        AuthenticatedUser user = getAuthenticatedUser();
        if (user == null) {
            return null;
        }
        Long userId = user.getUserId();
        return (userId != null && userId > 0) ? userId : null;
    }

    @Override
    public boolean hasAnyRole(String... roles) {
        if (roles == null || roles.length == 0) {
            return false;
        }

        AuthenticatedUser user = getAuthenticatedUser();
        if (user == null || user.getAuthorities() == null || user.getAuthorities().isEmpty()) {
            return false;
        }

        Set<String> targetRoles = new HashSet<>();
        for (String role : roles) {
            String normalized = normalizeRecognizedRole(role);
            if (normalized != null) {
                targetRoles.add(normalized);
            }
        }
        if (targetRoles.isEmpty()) {
            return false;
        }

        for (GrantedAuthority authority : user.getAuthorities()) {
            if (authority == null) {
                continue;
            }
            String normalizedAuthority = normalizeRecognizedRole(authority.getAuthority());
            if (normalizedAuthority != null && targetRoles.contains(normalizedAuthority)) {
                return true;
            }
        }

        return false;
    }

    private AuthenticatedUser getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser;
        }
        return null;
    }

    private String normalizeRecognizedRole(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) {
            return null;
        }
        String normalized = rawRole.trim().toUpperCase(Locale.ROOT);
        if (normalized.startsWith(SecurityConstants.ROLE_PREFIX)) {
            normalized = normalized.substring(SecurityConstants.ROLE_PREFIX.length());
        }
        return SecurityConstants.RECOGNIZED_ROLES.contains(normalized) ? normalized : null;
    }
}
