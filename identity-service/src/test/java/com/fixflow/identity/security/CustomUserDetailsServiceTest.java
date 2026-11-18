package com.fixflow.identity.security;

import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.enums.RoleName;
import com.fixflow.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsService Unit Tests")
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User testUser;
    private Role customerRole;

    @BeforeEach
    void setUp() {
        customerRole = Role.builder()
                .id(1L)
                .name(RoleName.CUSTOMER)
                .build();

        testUser = User.builder()
                .id(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("$2a$10$encodedPasswordHashHere")
                .phoneNumber("9876543210")
                .roles(new HashSet<>(Set.of(customerRole)))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("6. Successful User Lookup by Email")
    class SuccessfulLookupTests {

        @Test
        @DisplayName("Should return CustomUserDetails when user exists with given email")
        void loadUserByUsername_Success() {
            when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testUser));

            CustomUserDetails userDetails = customUserDetailsService.loadUserByUsername("john.doe@example.com");

            assertThat(userDetails).isNotNull();
            assertThat(userDetails.getId()).isEqualTo(100L);
            assertThat(userDetails.getUsername()).isEqualTo("john.doe@example.com");
            assertThat(userDetails.getPassword()).isEqualTo("$2a$10$encodedPasswordHashHere");
            assertThat(userDetails.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_CUSTOMER");

            verify(userRepository).findByEmail("john.doe@example.com");
        }

        @Test
        @DisplayName("Should return UserDetails interface type compatible instance")
        void loadUserByUsername_ReturnsUserDetailsInstance() {
            when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testUser));

            UserDetails userDetails = customUserDetailsService.loadUserByUsername("john.doe@example.com");

            assertThat(userDetails).isInstanceOf(CustomUserDetails.class);
            assertThat(userDetails.getUsername()).isEqualTo("john.doe@example.com");
            assertThat(userDetails.isEnabled()).isTrue();
            assertThat(userDetails.isAccountNonLocked()).isTrue();

            verify(userRepository).findByEmail("john.doe@example.com");
        }
    }

    @Nested
    @DisplayName("7. Case-Insensitive and Normalized Email Lookup")
    class CaseInsensitiveLookupTests {

        @Test
        @DisplayName("Should lowercase uppercase email before querying repository")
        void loadUserByUsername_UppercaseEmail_NormalizedToLowercase() {
            when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testUser));

            CustomUserDetails userDetails = customUserDetailsService.loadUserByUsername("JOHN.DOE@EXAMPLE.COM");

            assertThat(userDetails).isNotNull();
            assertThat(userDetails.getUsername()).isEqualTo("john.doe@example.com");

            verify(userRepository).findByEmail("john.doe@example.com");
        }

        @Test
        @DisplayName("Should trim whitespace from email before querying repository")
        void loadUserByUsername_WhitespaceEmail_Trimmed() {
            when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testUser));

            CustomUserDetails userDetails = customUserDetailsService.loadUserByUsername("  john.doe@example.com  ");

            assertThat(userDetails).isNotNull();
            assertThat(userDetails.getUsername()).isEqualTo("john.doe@example.com");

            verify(userRepository).findByEmail("john.doe@example.com");
        }

        @Test
        @DisplayName("Should both trim and lowercase mixed-case email with surrounding whitespace")
        void loadUserByUsername_MixedCaseAndWhitespace_Normalized() {
            when(userRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testUser));

            CustomUserDetails userDetails = customUserDetailsService.loadUserByUsername(" \t John.Doe@Example.COM \n ");

            assertThat(userDetails).isNotNull();
            assertThat(userDetails.getUsername()).isEqualTo("john.doe@example.com");

            verify(userRepository).findByEmail("john.doe@example.com");
        }

        @Test
        @DisplayName("Should use Locale.ROOT for case normalization (Turkish-I safety)")
        void loadUserByUsername_TurkishI_ShouldNormalizeWithLocaleRoot() {
            // "INFO@EXAMPLE.COM" lowercased with Locale.ROOT yields "info@example.com"
            // With Turkish locale it would yield "ınfo@example.com" (dotless i) — a bug
            when(userRepository.findByEmail("info@example.com")).thenReturn(Optional.of(testUser));

            customUserDetailsService.loadUserByUsername("INFO@EXAMPLE.COM");

            verify(userRepository).findByEmail("info@example.com");
        }
    }

    @Nested
    @DisplayName("8. UsernameNotFoundException for Unknown Users")
    class UnknownUserTests {

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user does not exist in repository")
        void loadUserByUsername_UserNotFound_ThrowsException() {
            when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("unknown@example.com"))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessage("User not found");

            verify(userRepository).findByEmail("unknown@example.com");
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when email is null")
        void loadUserByUsername_NullEmail_ThrowsException() {
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(null))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessageContaining("Email cannot be empty");

            verify(userRepository, never()).findByEmail(anyString());
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when email is empty string")
        void loadUserByUsername_EmptyEmail_ThrowsException() {
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(""))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessageContaining("Email cannot be empty");

            verify(userRepository, never()).findByEmail(anyString());
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when email is whitespace only")
        void loadUserByUsername_WhitespaceOnly_ThrowsException() {
            assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("   "))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessageContaining("Email cannot be empty");

            verify(userRepository, never()).findByEmail(anyString());
        }
    }
}
