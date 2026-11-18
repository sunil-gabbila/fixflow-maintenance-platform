package com.fixflow.identity.security;

import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.enums.RoleName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("CustomUserDetails Unit Tests")
class CustomUserDetailsTest {

    private User testUser;
    private Role customerRole;
    private Role adminRole;
    private Role managerRole;
    private Role technicianRole;

    @BeforeEach
    void setUp() {
        customerRole = Role.builder()
                .id(1L)
                .name(RoleName.CUSTOMER)
                .build();

        adminRole = Role.builder()
                .id(2L)
                .name(RoleName.ADMIN)
                .build();

        managerRole = Role.builder()
                .id(3L)
                .name(RoleName.MANAGER)
                .build();

        technicianRole = Role.builder()
                .id(4L)
                .name(RoleName.TECHNICIAN)
                .build();

        testUser = User.builder()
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
    }

    @Nested
    @DisplayName("1. UserDetails Username Mapping")
    class UsernameMappingTests {

        @Test
        @DisplayName("Should map email to username")
        void getUsername_ShouldReturnEmail() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails.getUsername()).isEqualTo("alice.smith@example.com");
        }
    }

    @Nested
    @DisplayName("2. Password Hash Mapping")
    class PasswordMappingTests {

        @Test
        @DisplayName("Should return existing BCrypt password hash")
        void getPassword_ShouldReturnPasswordHash() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails.getPassword())
                    .isEqualTo("$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG");
        }
    }

    @Nested
    @DisplayName("3. User ID Mapping")
    class UserIdMappingTests {

        @Test
        @DisplayName("Should expose user ID through getId() for authorization")
        void getId_ShouldReturnUserId() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails.getId()).isEqualTo(42L);
        }
    }

    @Nested
    @DisplayName("4. Correct ROLE_ Authority Mapping")
    class AuthorityMappingTests {

        @Test
        @DisplayName("Should map CUSTOMER role to ROLE_CUSTOMER authority")
        void getAuthorities_ShouldMapCustomerRole() {
            testUser.setRoles(new HashSet<>(Set.of(customerRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Should map ADMIN role to ROLE_ADMIN authority")
        void getAuthorities_ShouldMapAdminRole() {
            testUser.setRoles(new HashSet<>(Set.of(adminRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_ADMIN");
        }

        @Test
        @DisplayName("Should map MANAGER role to ROLE_MANAGER authority")
        void getAuthorities_ShouldMapManagerRole() {
            testUser.setRoles(new HashSet<>(Set.of(managerRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_MANAGER");
        }

        @Test
        @DisplayName("Should map TECHNICIAN role to ROLE_TECHNICIAN authority")
        void getAuthorities_ShouldMapTechnicianRole() {
            testUser.setRoles(new HashSet<>(Set.of(technicianRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_TECHNICIAN");
        }

        @Test
        @DisplayName("Should return empty authorities when user has no roles")
        void getAuthorities_ShouldReturnEmptyWhenNoRoles() {
            testUser.setRoles(new HashSet<>());
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails.getAuthorities()).isEmpty();
        }

        @Test
        @DisplayName("Should return empty authorities when roles set is null")
        void getAuthorities_ShouldReturnEmptyWhenRolesNull() {
            testUser.setRoles(null);
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails.getAuthorities()).isEmpty();
        }

        @Test
        @DisplayName("Should skip null role elements in roles set")
        void getAuthorities_ShouldSkipNullRoleElements() {
            Set<Role> rolesWithNull = new HashSet<>();
            rolesWithNull.add(customerRole);
            rolesWithNull.add(null);
            testUser.setRoles(rolesWithNull);
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Should skip roles with null name")
        void getAuthorities_ShouldSkipRolesWithNullName() {
            Role nullNameRole = Role.builder().id(99L).name(null).build();
            testUser.setRoles(new HashSet<>(Set.of(customerRole, nullNameRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Should return unmodifiable authorities collection")
        void getAuthorities_ShouldReturnUnmodifiableCollection() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThatThrownBy(() -> ((Collection<GrantedAuthority>) authorities).clear())
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("5. Multiple Role Mapping")
    class MultipleRoleMappingTests {

        @Test
        @DisplayName("Should map all existing roles (ADMIN, MANAGER, CUSTOMER, TECHNICIAN) with ROLE_ prefix")
        void getAuthorities_ShouldMapAllSupportedRoles() {
            testUser.setRoles(new HashSet<>(Set.of(adminRole, managerRole, customerRole, technicianRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactlyInAnyOrder(
                            "ROLE_ADMIN",
                            "ROLE_MANAGER",
                            "ROLE_CUSTOMER",
                            "ROLE_TECHNICIAN"
                    );
        }

        @Test
        @DisplayName("Should map combination of multiple roles correctly")
        void getAuthorities_ShouldMapMultipleRolesCorrectly() {
            testUser.setRoles(new HashSet<>(Set.of(adminRole, managerRole)));
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            assertThat(authorities)
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_MANAGER");
        }
    }

    @Nested
    @DisplayName("Account Status & Security Guarantees")
    class SecurityGuaranteesTests {

        @Test
        @DisplayName("Should return true for all account status flags")
        void accountStatusFlags_ShouldAllReturnTrue() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails.isAccountNonExpired()).isTrue();
            assertThat(userDetails.isAccountNonLocked()).isTrue();
            assertThat(userDetails.isCredentialsNonExpired()).isTrue();
            assertThat(userDetails.isEnabled()).isTrue();
        }

        @Test
        @DisplayName("Should never expose password or email in toString()")
        void toString_ShouldNeverExposePasswordOrEmail() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            String result = userDetails.toString();

            assertThat(result)
                    .doesNotContain(testUser.getPassword())
                    .doesNotContain("password")
                    .doesNotContain(testUser.getEmail())
                    .doesNotContain("alice.smith@example.com")
                    .contains("id=42")
                    .contains("ROLE_CUSTOMER");
        }

        @Test
        @DisplayName("Should throw NullPointerException if User is null in constructor")
        void constructor_ShouldThrowExceptionOnNullUser() {
            assertThatThrownBy(() -> new CustomUserDetails(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("User cannot be null");
        }
    }

    @Nested
    @DisplayName("Credential Erasure")
    class CredentialErasureTests {

        @Test
        @DisplayName("Should implement CredentialsContainer")
        void shouldImplementCredentialsContainer() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            assertThat(userDetails).isInstanceOf(CredentialsContainer.class);
        }

        @Test
        @DisplayName("Should nullify password after eraseCredentials()")
        void eraseCredentials_ShouldNullifyPassword() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);
            assertThat(userDetails.getPassword()).isNotNull();

            userDetails.eraseCredentials();

            assertThat(userDetails.getPassword()).isNull();
        }

        @Test
        @DisplayName("Should not mutate original User entity password after eraseCredentials()")
        void eraseCredentials_ShouldNotMutateOriginalUser() {
            String originalPassword = testUser.getPassword();
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            userDetails.eraseCredentials();

            assertThat(testUser.getPassword()).isEqualTo(originalPassword);
        }

        @Test
        @DisplayName("Should preserve other fields after eraseCredentials()")
        void eraseCredentials_ShouldPreserveOtherFields() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            userDetails.eraseCredentials();

            assertThat(userDetails.getId()).isEqualTo(42L);
            assertThat(userDetails.getUsername()).isEqualTo("alice.smith@example.com");
            assertThat(userDetails.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_CUSTOMER");
        }
    }

    @Nested
    @DisplayName("Encapsulation & Immutability")
    class EncapsulationTests {

        @Test
        @DisplayName("Should not expose the original User entity")
        void shouldNotExposeUserEntity() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            // CustomUserDetails no longer has a getUser() method
            assertThat(userDetails).isNotSameAs(testUser);
            assertThat(userDetails.getId()).isEqualTo(testUser.getId());
            assertThat(userDetails.getUsername()).isEqualTo(testUser.getEmail());
        }

        @Test
        @DisplayName("Authorities should not change after construction even if source entity is mutated")
        void authorities_ShouldBeSnapshotNotLiveView() {
            CustomUserDetails userDetails = new CustomUserDetails(testUser);

            // Mutate the source entity after construction
            testUser.setRoles(new HashSet<>(Set.of(adminRole, managerRole)));

            // Authorities must still reflect the original CUSTOMER role
            assertThat(userDetails.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_CUSTOMER");
        }
    }

    @Nested
    @DisplayName("Identity — no custom equals/hashCode")
    class IdentityTests {

        @Test
        @DisplayName("Two instances wrapping the same User are distinct objects (reference equality)")
        void twoInstances_ShouldNotBeEqualByDefault() {
            CustomUserDetails details1 = new CustomUserDetails(testUser);
            CustomUserDetails details2 = new CustomUserDetails(testUser);

            // Without custom equals, different instances are not equal
            assertThat(details1).isNotSameAs(details2);
        }

        @Test
        @DisplayName("Same instance should equal itself")
        void sameInstance_ShouldEqualItself() {
            CustomUserDetails details = new CustomUserDetails(testUser);

            assertThat(details).isEqualTo(details);
        }
    }
}
