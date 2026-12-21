package com.fixflow.identity.service.impl;

import com.fixflow.identity.constant.ErrorConstants;
import com.fixflow.identity.constant.SecurityConstants;
import com.fixflow.identity.dto.request.LoginRequest;
import com.fixflow.identity.dto.response.LoginResponse;
import com.fixflow.identity.dto.response.UserResponse;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.exception.ResourceNotFoundException;
import com.fixflow.identity.repository.UserRepository;
import com.fixflow.identity.security.CustomUserDetails;
import com.fixflow.identity.security.JwtService;
import com.fixflow.identity.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail() != null
                ? request.getEmail().trim().toLowerCase(Locale.ROOT)
                : "";

        log.info("Attempting authentication for user: {}", normalizedEmail);

        // 2. Authenticate email and password using AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        // 3. Obtain the authenticated principal
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // 4. Retrieve the corresponding user using existing repository/service conventions
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userDetails.getId());
                    return new ResourceNotFoundException(ErrorConstants.USER_RESOURCE, ErrorConstants.ID_FIELD,
                            userDetails.getId());
                });

        // 5. Generate JWT using the existing JwtService
        String accessToken = jwtService.generateToken(userDetails);

        // 6. Construct LoginResponse with 7. existing UserResponse representation
        UserResponse userResponse = UserResponse.fromEntity(user);

        log.info("User successfully authenticated with ID: {}", user.getId());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .tokenType(SecurityConstants.BEARER)
                .expiresIn(jwtService.getExpiration())
                .user(userResponse)
                .build();
    }
}
