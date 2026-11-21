package com.fixflow.identity.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtAuthenticationEntryPoint Unit Tests")
class JwtAuthenticationEntryPointTest {

    private JwtAuthenticationEntryPoint entryPoint;
    private ObjectMapper objectMapper;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        entryPoint = new JwtAuthenticationEntryPoint(objectMapper);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    @DisplayName("Should return 401 Unauthorized with WWW-Authenticate header and JSON ApiResponse on authentication failure")
    void commence_WithAuthenticationException_Returns401WithJsonBody() throws IOException {
        request.setRequestURI("/api/v1/users");
        AuthenticationException authException =
                new InsufficientAuthenticationException("Full authentication is required to access this resource");

        entryPoint.commence(request, response, authException);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer");
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);

        JsonNode root = objectMapper.readTree(response.getContentAsString());
        assertThat(root.get("success").asBoolean()).isFalse();
        assertThat(root.get("message").asText()).isEqualTo("Full authentication is required to access this resource");
        assertThat(root.has("timestamp")).isTrue();
    }

    @Test
    @DisplayName("Should use fallback message when authException is null")
    void commence_WithNullAuthException_ReturnsFallbackMessage() throws IOException {
        request.setRequestURI("/api/v1/users");

        entryPoint.commence(request, response, null);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer");

        JsonNode root = objectMapper.readTree(response.getContentAsString());
        assertThat(root.get("success").asBoolean()).isFalse();
        assertThat(root.get("message").asText()).isEqualTo("Full authentication is required to access this resource");
    }

    @Test
    @DisplayName("Should use fallback message when authException message is null")
    void commence_WithNullMessageInAuthException_ReturnsFallbackMessage() throws IOException {
        request.setRequestURI("/api/v1/users");
        AuthenticationException authException = new AuthenticationException(null) {};

        entryPoint.commence(request, response, authException);

        assertThat(response.getStatus()).isEqualTo(401);
        JsonNode root = objectMapper.readTree(response.getContentAsString());
        assertThat(root.get("success").asBoolean()).isFalse();
        assertThat(root.get("message").asText()).isEqualTo("Full authentication is required to access this resource");
    }

    @Test
    @DisplayName("Should not write to response when response is already committed")
    void commence_WhenResponseIsCommitted_DoesNothing() throws IOException {
        request.setRequestURI("/api/v1/users");
        response.setCommitted(true);
        AuthenticationException authException =
                new InsufficientAuthenticationException("Full authentication is required to access this resource");

        entryPoint.commence(request, response, authException);

        assertThat(response.getContentAsString()).isEmpty();
    }
}
