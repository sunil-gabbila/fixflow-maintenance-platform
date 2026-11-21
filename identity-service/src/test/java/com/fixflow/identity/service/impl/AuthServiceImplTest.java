package com.fixflow.identity.service.impl;

import com.fixflow.identity.dto.request.LoginRequest;
import com.fixflow.identity.dto.response.LoginResponse;
import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.enums.RoleName;
import com.fixflow.identity.exception.ResourceNotFoundException;
import com.fixflow.identity.repository.UserRepository;
import com.fixflow.identity.security.CustomUserDetails;
import com.fixflow.identity.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl Unit Tests")
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private Role customerRole;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        customerRole = Role.builder()
                .id(1L)
                .name(RoleName.CUSTOMER)
                .build();

        testUser = User.builder()
                .id(10L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("$2a$10$hashedpasswordstringthatshouldneverbeleaked")
                .phoneNumber("+1234567890")
                .roles(new HashSet<>(Set.of(customerRole)))
                .createdAt(LocalDateTime.of(2026, 1, 1, 12, 0))
                .updatedAt(LocalDateTime.of(2026, 1, 1, 12, 0))
                .build();

        userDetails = new CustomUserDetails(testUser);
    }

    @Nested
    @DisplayName("Successful Login Flow")
    class SuccessfulLoginTests {

        @Test
        @DisplayName("Should successfully authenticate user, generate JWT, and return LoginResponse")
        void shouldSuccessfullyAuthenticateAndReturnLoginResponse() {
            LoginRequest request = LoginRequest.builder()
                    .email("john.doe@example.com")
                    .password("Password@123")
                    .build();

            Authentication authResult = mock(Authentication.class);
            when(authResult.getPrincipal()).thenReturn(userDetails);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authResult);
            when(userRepository.findById(10L)).thenReturn(Optional.of(testUser));
            when(jwtService.generateToken(userDetails)).thenReturn("mocked.jwt.token");
            when(jwtService.getExpiration()).thenReturn(86400000L);

            LoginResponse response = authService.login(request);

            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("mocked.jwt.token");
            assertThat(response.getTokenType()).isEqualTo("Bearer");
            assertThat(response.getExpiresIn()).isEqualTo(86400000L);

            // Verify user information
            assertThat(response.getUser()).isNotNull();
            assertThat(response.getUser().getId()).isEqualTo(10L);
            assertThat(response.getUser().getEmail()).isEqualTo("john.doe@example.com");
            assertThat(response.getUser().getFirstName()).isEqualTo("John");
            assertThat(response.getUser().getLastName()).isEqualTo("Doe");
            assertThat(response.getUser().getPhoneNumber()).isEqualTo("+1234567890");
            assertThat(response.getUser().getRoles()).containsExactly("CUSTOMER");

            // Verify interactions
            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(userRepository).findById(10L);
            verify(jwtService).generateToken(userDetails);
            verify(jwtService).getExpiration();
        }

        @Test
        @DisplayName("Should normalize email (trim and lowercase) before passing to AuthenticationManager")
        void shouldNormalizeEmailBeforeAuthentication() {
            LoginRequest request = LoginRequest.builder()
                    .email("   JOHN.DOE@EXAMPLE.COM   ")
                    .password("Password@123")
                    .build();

            Authentication authResult = mock(Authentication.class);
            when(authResult.getPrincipal()).thenReturn(userDetails);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authResult);
            when(userRepository.findById(10L)).thenReturn(Optional.of(testUser));
            when(jwtService.generateToken(userDetails)).thenReturn("mocked.jwt.token");
            when(jwtService.getExpiration()).thenReturn(86400000L);

            authService.login(request);

            ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                    ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
            verify(authenticationManager).authenticate(captor.capture());

            UsernamePasswordAuthenticationToken capturedToken = captor.getValue();
            assertThat(capturedToken.getPrincipal()).isEqualTo("john.doe@example.com");
            assertThat(capturedToken.getCredentials()).isEqualTo("Password@123");
        }
    }

    @Nested
    @DisplayName("Authentication Failure Scenarios")
    class AuthenticationFailureTests {

        @Test
        @DisplayName("Should throw BadCredentialsException when password is incorrect")
        void shouldThrowBadCredentialsExceptionWhenPasswordIsIncorrect() {
            LoginRequest request = LoginRequest.builder()
                    .email("john.doe@example.com")
                    .password("WrongPassword")
                    .build();

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Bad credentials");

            verify(userRepository, never()).findById(any());
            verify(jwtService, never()).generateToken(any(CustomUserDetails.class));
        }

        @Test
        @DisplayName("Should throw BadCredentialsException when email is not found")
        void shouldThrowBadCredentialsExceptionWhenEmailNotFound() {
            LoginRequest request = LoginRequest.builder()
                    .email("nonexistent@example.com")
                    .password("AnyPassword")
                    .build();

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Bad credentials");

            verify(userRepository, never()).findById(any());
            verify(jwtService, never()).generateToken(any(CustomUserDetails.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException if user entity is not found in repository")
        void shouldThrowResourceNotFoundExceptionIfUserEntityMissing() {
            LoginRequest request = LoginRequest.builder()
                    .email("john.doe@example.com")
                    .password("Password@123")
                    .build();

            Authentication authResult = mock(Authentication.class);
            when(authResult.getPrincipal()).thenReturn(userDetails);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authResult);
            when(userRepository.findById(10L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(jwtService, never()).generateToken(any(CustomUserDetails.class));
        }
    }
}
