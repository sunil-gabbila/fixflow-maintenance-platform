package com.fixflow.identity.security;

import com.fixflow.identity.constant.ApiConstants;
import com.fixflow.identity.constant.SecurityConstants;
import tools.jackson.databind.ObjectMapper;
import com.fixflow.identity.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Authentication entry point for FixFlow Identity Service.
 * Handles unauthorized access attempts to protected endpoints by returning
 * HTTP 401 Unauthorized with a WWW-Authenticate header and a standardized JSON ApiResponse.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        log.warn("Unauthorized access attempt to {}: {}", request.getRequestURI(),
                authException != null ? authException.getMessage() : ApiConstants.UNAUTHENTICATED);

        if (response.isCommitted()) {
            log.trace("Response already committed. Skipping authentication entry point handling.");
            return;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, SecurityConstants.BEARER);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ApiResponse<Void> apiResponse = ApiResponse.error(
                authException != null && authException.getMessage() != null
                        ? authException.getMessage()
                        : ApiConstants.AUTHENTICATION_REQUIRED
        );

        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
        response.getWriter().flush();
    }
}
