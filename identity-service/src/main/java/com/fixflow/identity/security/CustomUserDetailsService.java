package com.fixflow.identity.security;

import com.fixflow.identity.constant.SecurityConstants;
import com.fixflow.identity.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Custom UserDetailsService implementation that retrieves user credentials and roles
 * from the database using UserRepository and wraps the result in CustomUserDetails.
 */
@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads a user by email address (which acts as the username in FixFlow).
     * Normalizes the input email by trimming whitespace and converting to lowercase
     * using Locale.ROOT for consistent behavior across all JVM locales.
     *
     * @param username the email identifying the user whose data is required
     * @return a fully populated CustomUserDetails instance
     * @throws UsernameNotFoundException if the user could not be found or email is invalid
     */
    @Override
    @Transactional(readOnly = true)
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.trim().isEmpty()) {
            log.warn("Authentication failed: email parameter is null or empty");
            throw new UsernameNotFoundException(SecurityConstants.EMAIL_CANNOT_BE_EMPTY);
        }

        String normalizedEmail = username.trim().toLowerCase(Locale.ROOT);
        log.debug("Loading user by email lookup");

        return userRepository.findByEmail(normalizedEmail)
                .map(CustomUserDetails::new)
                .orElseThrow(() -> {
                    log.warn("Authentication failed: no account found for the provided email");
                    return new UsernameNotFoundException(SecurityConstants.USER_NOT_FOUND);
                });
    }
}
