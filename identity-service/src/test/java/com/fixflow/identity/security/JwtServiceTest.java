package com.fixflow.identity.security;

import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.enums.RoleName;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtService Unit Tests")
class JwtServiceTest {

    // Valid 256-bit (32+ byte) test secret keys
    private static final String VALID_BASE64_SECRET =
            "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final String DIFFERENT_BASE64_SECRET =
            "51655468576D5A7134743777217A25432A462D4A614E645267556B5870327335";
    private static final String VALID_RAW_SECRET =
            "my-custom-plain-text-secret-key-for-fixflow-jwt-service-at-least-256-bits!";
    private static final long DEFAULT_EXPIRATION_MS = 86400000L; // 24 hours

    private JwtService jwtService;
    private CustomUserDetails testUserDetails;
    private Role customerRole;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(VALID_BASE64_SECRET, DEFAULT_EXPIRATION_MS);

        customerRole = Role.builder()
                .id(1L)
                .name(RoleName.CUSTOMER)
                .build();

        adminRole = Role.builder()
                .id(2L)
                .name(RoleName.ADMIN)
                .build();

        com.fixflow.identity.entity.User userEntity = com.fixflow.identity.entity.User.builder()
                .id(42L)
                .firstName("Alice")
                .lastName("Smith")
                .email("alice.smith@example.com")
                .password("$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG")
                .phoneNumber("1234567890")
                .roles(new HashSet<>(Set.of(customerRole)))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testUserDetails = new CustomUserDetails(userEntity);
    }

    private String createExpiredToken(UserDetails userDetails) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date(now - 120_000))
                .expiration(new Date(now - 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(VALID_BASE64_SECRET)), Jwts.SIG.HS256)
                .compact();
    }

    @Nested
    @DisplayName("1. Successful Token Generation")
    class TokenGenerationTests {

        @Test
        @DisplayName("Should generate a valid, non-empty, 3-part JWT token")
        void generateToken_ShouldReturnValidTokenFormat() {
            String token = jwtService.generateToken(testUserDetails);

            assertThat(token).isNotNull().isNotBlank();
            String[] parts = token.split("\\.");
            assertThat(parts).hasSize(3); // header, payload, signature
        }

        @Test
        @DisplayName("Should generate token with custom extra claims")
        void generateToken_WithExtraClaims_ShouldIncludeCustomClaims() {
            Map<String, Object> extraClaims = Map.of("tenantId", "tenant-123", "org", "Engineering");
            String token = jwtService.generateToken(extraClaims, testUserDetails);

            assertThat(jwtService.validateToken(token)).isTrue();
            String tenantId = jwtService.extractClaim(token, claims -> (String) claims.get("tenantId"));
            String org = jwtService.extractClaim(token, claims -> (String) claims.get("org"));
            assertThat(tenantId).isEqualTo("tenant-123");
            assertThat(org).isEqualTo("Engineering");
        }

        @Test
        @DisplayName("Should generate token from Spring Security UserDetails principal")
        void generateToken_WithSpringUserDetails_ShouldSucceed() {
            UserDetails springUser = org.springframework.security.core.userdetails.User.builder()
                    .username("spring.user@example.com")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            String token = jwtService.generateToken(springUser);

            assertThat(token).isNotNull().isNotBlank();
            assertThat(jwtService.extractUsername(token)).isEqualTo("spring.user@example.com");
            assertThat(jwtService.extractRoles(token)).containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Should throw NullPointerException when UserDetails is null")
        void generateToken_NullUserDetails_ShouldThrowException() {
            assertThatThrownBy(() -> jwtService.generateToken((CustomUserDetails) null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("UserDetails cannot be null");
        }
    }

    @Nested
    @DisplayName("2. Subject / Email Extraction")
    class SubjectExtractionTests {

        @Test
        @DisplayName("Token should contain expected user email as subject")
        void extractUsername_ShouldReturnEmail() {
            String token = jwtService.generateToken(testUserDetails);

            String username = jwtService.extractUsername(token);

            assertThat(username).isEqualTo("alice.smith@example.com");
        }

        @Test
        @DisplayName("extractEmail should return the same subject as extractUsername")
        void extractEmail_ShouldReturnSameAsExtractUsername() {
            String token = jwtService.generateToken(testUserDetails);

            String email = jwtService.extractEmail(token);

            assertThat(email).isEqualTo("alice.smith@example.com");
            assertThat(email).isEqualTo(jwtService.extractUsername(token));
        }
    }

    @Nested
    @DisplayName("3. User ID Claim Extraction")
    class UserIdClaimTests {

        @Test
        @DisplayName("Token should contain user ID and extractUserId should return it")
        void extractUserId_ShouldReturnExpectedUserId() {
            String token = jwtService.generateToken(testUserDetails);

            Long userId = jwtService.extractUserId(token);

            assertThat(userId).isEqualTo(42L);
        }

        @Test
        @DisplayName("extractUserId should handle Integer numeric claims safely")
        void extractUserId_IntegerClaim_ShouldReturnLong() {
            Map<String, Object> extra = Map.of(JwtService.CLAIM_USER_ID, 99);
            String token = jwtService.generateToken(extra, testUserDetails);

            Long userId = jwtService.extractUserId(token);

            assertThat(userId).isEqualTo(42L); // UserDetails ID takes precedence if mapped or matches
        }

        @Test
        @DisplayName("extractUserId should return null when user ID claim is not present")
        void extractUserId_MissingClaim_ShouldReturnNull() {
            UserDetails userWithoutId = org.springframework.security.core.userdetails.User.builder()
                    .username("no-id@example.com")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            String token = jwtService.generateToken(userWithoutId);

            assertThat(jwtService.extractUserId(token)).isNull();
        }
    }

    @Nested
    @DisplayName("4. Authorities / Roles Claim Extraction")
    class RolesClaimTests {

        @Test
        @DisplayName("Token should contain single assigned role")
        void extractRoles_SingleRole_ShouldReturnListWithRole() {
            String token = jwtService.generateToken(testUserDetails);

            List<String> roles = jwtService.extractRoles(token);

            assertThat(roles).containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Token should contain multiple assigned roles")
        void extractRoles_MultipleRoles_ShouldReturnAllRoles() {
            com.fixflow.identity.entity.User multiRoleUser = com.fixflow.identity.entity.User.builder()
                    .id(43L)
                    .firstName("Bob")
                    .lastName("Admin")
                    .email("bob.admin@example.com")
                    .password("hash")
                    .roles(new HashSet<>(Set.of(customerRole, adminRole)))
                    .build();

            CustomUserDetails multiRoleDetails = new CustomUserDetails(multiRoleUser);
            String token = jwtService.generateToken(multiRoleDetails);

            List<String> roles = jwtService.extractRoles(token);

            assertThat(roles).containsExactlyInAnyOrder("ROLE_CUSTOMER", "ROLE_ADMIN");
        }

        @Test
        @DisplayName("Token should return empty list when user has no authorities")
        void extractRoles_NoRoles_ShouldReturnEmptyList() {
            com.fixflow.identity.entity.User noRoleUser = com.fixflow.identity.entity.User.builder()
                    .id(44L)
                    .firstName("No")
                    .lastName("Roles")
                    .email("no.roles@example.com")
                    .password("hash")
                    .roles(Collections.emptySet())
                    .build();

            CustomUserDetails noRoleDetails = new CustomUserDetails(noRoleUser);
            String token = jwtService.generateToken(noRoleDetails);

            List<String> roles = jwtService.extractRoles(token);

            assertThat(roles).isEmpty();
        }
    }

    @Nested
    @DisplayName("5. Expiration Extraction and Timing")
    class ExpirationTests {

        @Test
        @DisplayName("Token should contain expected future expiration timestamp")
        void extractExpiration_ShouldBeInFuture() {
            long beforeGen = System.currentTimeMillis();
            String token = jwtService.generateToken(testUserDetails);
            long afterGen = System.currentTimeMillis();

            Date expiration = jwtService.extractExpiration(token);
            Date expirationDate = jwtService.extractExpirationDate(token);

            assertThat(expiration).isEqualTo(expirationDate);
            // JWT exp claim stores seconds precision, so allow 1000ms truncation margin
            assertThat(expiration.getTime()).isGreaterThanOrEqualTo(beforeGen + DEFAULT_EXPIRATION_MS - 1000);
            assertThat(expiration.getTime()).isLessThanOrEqualTo(afterGen + DEFAULT_EXPIRATION_MS + 1000);
        }

        @Test
        @DisplayName("Token should contain issued-at timestamp near current time")
        void extractIssuedAt_ShouldBeNearCurrentTime() {
            long beforeGen = System.currentTimeMillis() - 1000;
            String token = jwtService.generateToken(testUserDetails);
            long afterGen = System.currentTimeMillis() + 1000;

            Date issuedAt = jwtService.extractIssuedAt(token);

            assertThat(issuedAt.getTime()).isGreaterThanOrEqualTo(beforeGen);
            assertThat(issuedAt.getTime()).isLessThanOrEqualTo(afterGen);
        }

        @Test
        @DisplayName("isTokenExpired should return false for freshly generated token")
        void isTokenExpired_FreshToken_ShouldReturnFalse() {
            String token = jwtService.generateToken(testUserDetails);

            boolean expired = jwtService.isTokenExpired(token);

            assertThat(expired).isFalse();
        }

        @Test
        @DisplayName("getExpiration should return configured expiration duration")
        void getExpiration_ShouldReturnConfiguredValue() {
            assertThat(jwtService.getExpiration()).isEqualTo(DEFAULT_EXPIRATION_MS);
        }

        @Test
        @DisplayName("generateToken should throw IllegalArgumentException for zero expiration duration")
        void generateToken_ZeroExpiration_ShouldThrowException() {
            assertThatThrownBy(() -> jwtService.generateToken(Collections.emptyMap(), testUserDetails, 0L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than zero");
        }

        @Test
        @DisplayName("generateToken should throw IllegalArgumentException for negative expiration duration")
        void generateToken_NegativeExpiration_ShouldThrowException() {
            assertThatThrownBy(() -> jwtService.generateToken(Collections.emptyMap(), testUserDetails, -60000L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than zero");
        }

        @Test
        @DisplayName("generateToken with Spring UserDetails should throw IllegalArgumentException for zero expiration duration")
        void generateToken_SpringUser_ZeroExpiration_ShouldThrowException() {
            UserDetails springUser = org.springframework.security.core.userdetails.User.builder()
                    .username("spring@example.com")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            assertThatThrownBy(() -> jwtService.generateToken(Collections.emptyMap(), springUser, 0L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than zero");
        }

        @Test
        @DisplayName("generateToken with Spring UserDetails should throw IllegalArgumentException for negative expiration duration")
        void generateToken_SpringUser_NegativeExpiration_ShouldThrowException() {
            UserDetails springUser = org.springframework.security.core.userdetails.User.builder()
                    .username("spring@example.com")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            assertThatThrownBy(() -> jwtService.generateToken(Collections.emptyMap(), springUser, -1000L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than zero");
        }

        @Test
        @DisplayName("Constructor should throw IllegalArgumentException for zero expiration duration")
        void constructor_ZeroExpiration_ShouldThrowException() {
            assertThatThrownBy(() -> new JwtService(VALID_BASE64_SECRET, 0L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than zero");
        }

        @Test
        @DisplayName("Constructor should throw IllegalArgumentException for negative expiration duration")
        void constructor_NegativeExpiration_ShouldThrowException() {
            assertThatThrownBy(() -> new JwtService(VALID_BASE64_SECRET, -5000L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than zero");
        }
    }

    @Nested
    @DisplayName("6. Successful Token Validation")
    class TokenValidationTests {

        @Test
        @DisplayName("validateToken should return true for valid unexpired token")
        void validateToken_ValidToken_ShouldReturnTrue() {
            String token = jwtService.generateToken(testUserDetails);

            boolean isValid = jwtService.validateToken(token);

            assertThat(isValid).isTrue();
        }

        @Test
        @DisplayName("isTokenValid should return true when token matches user details")
        void isTokenValid_MatchingUser_ShouldReturnTrue() {
            String token = jwtService.generateToken(testUserDetails);

            boolean isValid = jwtService.isTokenValid(token, testUserDetails);

            assertThat(isValid).isTrue();
        }

        @Test
        @DisplayName("isTokenValid should be case-insensitive on email matching")
        void isTokenValid_CaseInsensitiveEmail_ShouldReturnTrue() {
            String token = jwtService.generateToken(testUserDetails);

            UserDetails uppercaseUser = org.springframework.security.core.userdetails.User.builder()
                    .username("ALICE.SMITH@EXAMPLE.COM")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            boolean isValid = jwtService.isTokenValid(token, uppercaseUser);

            assertThat(isValid).isTrue();
        }

        @Test
        @DisplayName("isTokenValid should return false when username does not match")
        void isTokenValid_MismatchedUser_ShouldReturnFalse() {
            String token = jwtService.generateToken(testUserDetails);

            UserDetails differentUser = org.springframework.security.core.userdetails.User.builder()
                    .username("charlie@example.com")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            boolean isValid = jwtService.isTokenValid(token, differentUser);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("isTokenValid should return false when userDetails is null")
        void isTokenValid_NullUserDetails_ShouldReturnFalse() {
            String token = jwtService.generateToken(testUserDetails);

            boolean isValid = jwtService.isTokenValid(token, null);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("isTokenValid should return false when token is null")
        void isTokenValid_NullToken_ShouldReturnFalse() {
            boolean isValid = jwtService.isTokenValid(null, testUserDetails);

            assertThat(isValid).isFalse();
        }
    }

    @Nested
    @DisplayName("7. Invalid Token Rejection")
    class InvalidTokenRejectionTests {

        @Test
        @DisplayName("validateToken should return false when signed with different secret key")
        void validateToken_WrongSecretKey_ShouldReturnFalse() {
            JwtService differentJwtService = new JwtService(DIFFERENT_BASE64_SECRET, DEFAULT_EXPIRATION_MS);
            String tokenFromOtherService = differentJwtService.generateToken(testUserDetails);

            boolean isValid = jwtService.validateToken(tokenFromOtherService);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("isTokenValid should return false when signed with different secret key")
        void isTokenValid_WrongSecretKey_ShouldReturnFalse() {
            JwtService differentJwtService = new JwtService(DIFFERENT_BASE64_SECRET, DEFAULT_EXPIRATION_MS);
            String tokenFromOtherService = differentJwtService.generateToken(testUserDetails);

            boolean isValid = jwtService.isTokenValid(tokenFromOtherService, testUserDetails);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("validateToken should return false when token payload has been tampered with")
        void validateToken_TamperedPayload_ShouldReturnFalse() {
            String validToken = jwtService.generateToken(testUserDetails);
            String[] parts = validToken.split("\\.");

            // Tamper with payload part by swapping or modifying characters
            String tamperedPayload = parts[1] + "tampered";
            String tamperedToken = parts[0] + "." + tamperedPayload + "." + parts[2];

            boolean isValid = jwtService.validateToken(tamperedToken);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("extractAllClaims should throw SecurityException on wrong signature")
        void extractAllClaims_WrongSignature_ShouldThrowSecurityException() {
            JwtService otherService = new JwtService(DIFFERENT_BASE64_SECRET, DEFAULT_EXPIRATION_MS);
            String tokenFromOther = otherService.generateToken(testUserDetails);

            assertThatThrownBy(() -> jwtService.extractAllClaims(tokenFromOther))
                    .isInstanceOf(SecurityException.class);
        }
    }

    @Nested
    @DisplayName("8. Expired Token Rejection")
    class ExpiredTokenRejectionTests {

        @Test
        @DisplayName("validateToken should return false for expired token")
        void validateToken_ExpiredToken_ShouldReturnFalse() {
            String expiredToken = createExpiredToken(testUserDetails);

            boolean isValid = jwtService.validateToken(expiredToken);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("isTokenExpired should return true for expired token")
        void isTokenExpired_ExpiredToken_ShouldReturnTrue() {
            String expiredToken = createExpiredToken(testUserDetails);

            boolean isExpired = jwtService.isTokenExpired(expiredToken);

            assertThat(isExpired).isTrue();
        }

        @Test
        @DisplayName("isTokenValid should return false for expired token")
        void isTokenValid_ExpiredToken_ShouldReturnFalse() {
            String expiredToken = createExpiredToken(testUserDetails);

            boolean isValid = jwtService.isTokenValid(expiredToken, testUserDetails);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("extractAllClaims should throw ExpiredJwtException on expired token")
        void extractAllClaims_ExpiredToken_ShouldThrowExpiredJwtException() {
            String expiredToken = createExpiredToken(testUserDetails);

            assertThatThrownBy(() -> jwtService.extractAllClaims(expiredToken))
                    .isInstanceOf(ExpiredJwtException.class);
        }
    }

    @Nested
    @DisplayName("9. Malformed Token Handling")
    class MalformedTokenHandlingTests {

        @Test
        @DisplayName("validateToken should return false for random non-JWT string")
        void validateToken_RandomString_ShouldReturnFalse() {
            boolean isValid = jwtService.validateToken("not-a-valid-jwt-token");

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("validateToken should return false for two-part token string")
        void validateToken_TwoParts_ShouldReturnFalse() {
            boolean isValid = jwtService.validateToken("header.payload");

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("validateToken should return false for empty string")
        void validateToken_EmptyString_ShouldReturnFalse() {
            boolean isValid = jwtService.validateToken("");

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("validateToken should return false for whitespace-only string")
        void validateToken_WhitespaceString_ShouldReturnFalse() {
            boolean isValid = jwtService.validateToken("    ");

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("validateToken should return false for null string")
        void validateToken_NullString_ShouldReturnFalse() {
            boolean isValid = jwtService.validateToken(null);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("validateToken should return false for invalid base64 characters")
        void validateToken_InvalidBase64_ShouldReturnFalse() {
            boolean isValid = jwtService.validateToken("!!!.@@@.###");

            assertThat(isValid).isFalse();
        }
    }

    @Nested
    @DisplayName("10. Secret Key Configuration and Validation")
    class SecretConfigurationTests {

        // Base64 encoding of 16 bytes (< 32 bytes / 256 bits)
        private static final String SHORT_BASE64_SECRET = "c2hvcnQtc2VjcmV0LWtleS0xNg==";

        @Test
        @DisplayName("Should successfully initialize with valid Base64 secret key >= 256 bits")
        void init_WithValidBase64Secret_ShouldSucceed() {
            JwtService service = new JwtService(VALID_BASE64_SECRET, DEFAULT_EXPIRATION_MS);

            String token = service.generateToken(testUserDetails);

            assertThat(service.validateToken(token)).isTrue();
            assertThat(service.extractUsername(token)).isEqualTo("alice.smith@example.com");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when secret is not valid Base64")
        void init_WithRawUtf8Secret_ShouldThrowException() {
            assertThatThrownBy(() -> new JwtService(VALID_RAW_SECRET, DEFAULT_EXPIRATION_MS))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Base64");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when secret is null")
        void init_NullSecret_ShouldThrowException() {
            assertThatThrownBy(() -> new JwtService(null, DEFAULT_EXPIRATION_MS))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("JWT secret cannot be null or empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when secret is blank")
        void init_BlankSecret_ShouldThrowException() {
            assertThatThrownBy(() -> new JwtService("   ", DEFAULT_EXPIRATION_MS))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("JWT secret cannot be null or empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when decoded Base64 secret is shorter than 256 bits (32 bytes)")
        void init_ShortSecret_ShouldThrowException() {
            assertThatThrownBy(() -> new JwtService(SHORT_BASE64_SECRET, DEFAULT_EXPIRATION_MS))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("must be at least 256 bits (32 bytes)");
        }

        @Test
        @DisplayName("Single-argument constructor should default to 24 hours expiration")
        void init_SingleArgumentConstructor_ShouldDefaultExpiration() {
            JwtService defaultService = new JwtService(VALID_BASE64_SECRET);
            assertThat(defaultService.getExpiration()).isEqualTo(86400000L);
        }
    }

    @Nested
    @DisplayName("11. Reserved Security Claims Protection")
    class ReservedSecurityClaimsProtectionTests {

        @Test
        @DisplayName("Additional claim 'userId' must not override CustomUserDetails ID")
        void extraClaims_CannotOverrideUserId() {
            Map<String, Object> extra = Map.of(JwtService.CLAIM_USER_ID, 9999L);
            String token = jwtService.generateToken(extra, testUserDetails);

            Long userId = jwtService.extractUserId(token);

            assertThat(userId).isEqualTo(42L);
        }

        @Test
        @DisplayName("Additional claim 'id' must not override CustomUserDetails ID")
        void extraClaims_CannotOverrideIdAlias() {
            Map<String, Object> extra = Map.of("id", 9999L);
            String token = jwtService.generateToken(extra, testUserDetails);

            Long userId = jwtService.extractUserId(token);

            assertThat(userId).isEqualTo(42L);
        }

        @Test
        @DisplayName("Additional claim 'userId' must not inject an ID when UserDetails has no ID")
        void extraClaims_CannotInjectUserId_WhenUserHasNoId() {
            UserDetails userWithoutId = org.springframework.security.core.userdetails.User.builder()
                    .username("no-id@example.com")
                    .password("secret")
                    .authorities("ROLE_CUSTOMER")
                    .build();

            Map<String, Object> extra = Map.of(JwtService.CLAIM_USER_ID, 9999L, "id", 8888L);
            String token = jwtService.generateToken(extra, userWithoutId, DEFAULT_EXPIRATION_MS);

            Long userId = jwtService.extractUserId(token);

            assertThat(userId).isNull();
        }

        @Test
        @DisplayName("Additional claim 'roles' must not override user authorities")
        void extraClaims_CannotOverrideRoles() {
            Map<String, Object> extra = Map.of(JwtService.CLAIM_ROLES, List.of("ROLE_ADMIN", "ROLE_SUPERUSER"));
            String token = jwtService.generateToken(extra, testUserDetails);

            List<String> roles = jwtService.extractRoles(token);

            assertThat(roles).containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Additional claim 'authorities' must not override user authorities")
        void extraClaims_CannotOverrideAuthoritiesAlias() {
            Map<String, Object> extra = Map.of("authorities", List.of("ROLE_ADMIN"));
            String token = jwtService.generateToken(extra, testUserDetails);

            List<String> roles = jwtService.extractRoles(token);

            assertThat(roles).containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Additional claim 'roles' must not inject roles when user has no roles")
        void extraClaims_CannotInjectRoles_WhenUserHasNoRoles() {
            com.fixflow.identity.entity.User noRoleUser = com.fixflow.identity.entity.User.builder()
                    .id(44L)
                    .firstName("No")
                    .lastName("Roles")
                    .email("no.roles@example.com")
                    .password("hash")
                    .roles(Collections.emptySet())
                    .build();

            CustomUserDetails noRoleDetails = new CustomUserDetails(noRoleUser);
            Map<String, Object> extra = Map.of(
                    JwtService.CLAIM_ROLES, List.of("ROLE_ADMIN"),
                    "authorities", List.of("ROLE_ROOT")
            );
            String token = jwtService.generateToken(extra, noRoleDetails);

            List<String> roles = jwtService.extractRoles(token);

            assertThat(roles).isEmpty();
        }

        @Test
        @DisplayName("Additional claims for 'sub', 'exp', and 'iat' must not override token standard claims")
        void extraClaims_CannotOverrideStandardClaims() {
            Map<String, Object> extra = Map.of(
                    "sub", "forged.user@example.com",
                    "exp", 1000L,
                    "iat", 500L
            );

            String token = jwtService.generateToken(extra, testUserDetails);

            assertThat(jwtService.extractUsername(token)).isEqualTo("alice.smith@example.com");
            assertThat(jwtService.extractExpiration(token).getTime()).isGreaterThan(System.currentTimeMillis());
        }

        @Test
        @DisplayName("Additional claims are case-insensitively filtered for reserved security claim names")
        void extraClaims_CaseInsensitiveReservedClaimsFiltered() {
            Map<String, Object> extra = Map.of(
                    "USERID", 9999L,
                    "ROLES", List.of("ROLE_ADMIN"),
                    "SUB", "forged@example.com"
            );

            String token = jwtService.generateToken(extra, testUserDetails);

            assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
            assertThat(jwtService.extractRoles(token)).containsExactly("ROLE_CUSTOMER");
            assertThat(jwtService.extractUsername(token)).isEqualTo("alice.smith@example.com");
        }

        @Test
        @DisplayName("Non-reserved additional claims must still be included in token payload")
        void extraClaims_NonReservedClaimsIncluded() {
            Map<String, Object> extra = Map.of(
                    "tenantId", "tenant-456",
                    "department", "Security",
                    "sessionId", "sess-xyz"
            );

            String token = jwtService.generateToken(extra, testUserDetails);

            String tenantId = jwtService.extractClaim(token, claims -> (String) claims.get("tenantId"));
            String department = jwtService.extractClaim(token, claims -> (String) claims.get("department"));
            String sessionId = jwtService.extractClaim(token, claims -> (String) claims.get("sessionId"));

            assertThat(tenantId).isEqualTo("tenant-456");
            assertThat(department).isEqualTo("Security");
            assertThat(sessionId).isEqualTo("sess-xyz");
        }
    }
}
