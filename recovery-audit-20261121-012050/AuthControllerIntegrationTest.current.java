package com.fixflow.identity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fixflow.identity.dto.request.RegisterRequest;
import com.fixflow.identity.repository.UserRepository;
import com.fixflow.identity.security.JwtService;
import com.fixflow.identity.service.UserService;
import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.enums.RoleName;
import com.fixflow.identity.repository.RoleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import org.springframework.test.context.web.ServletTestExecutionListener;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestExecutionListeners({
        ServletTestExecutionListener.class,
        DependencyInjectionTestExecutionListener.class,
        DirtiesContextTestExecutionListener.class,
        TransactionalTestExecutionListener.class
})
class AuthControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RoleRepository roleRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        userRepository.deleteAll();
    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
    // ==========================================
    // Registration Regression Tests
    // ==========================================

    @Nested
    @DisplayName("Registration Endpoint (Regression)")
    class RegistrationTests {

        @Test
        @DisplayName("POST /api/v1/auth/register - 201 Created on valid request")
        void testRegisterEndpoint_Success() throws Exception {
            String requestJson = """
                    {
                      "firstName": "Test",
                      "lastName": "User",
                      "email": "test@example.com",
                      "password": "Test@123",
                      "phoneNumber": "9876543210"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("User registered successfully"))
                    .andExpect(jsonPath("$.data.id").isNumber())
                    .andExpect(jsonPath("$.data.firstName").value("Test"))
                    .andExpect(jsonPath("$.data.lastName").value("User"))
                    .andExpect(jsonPath("$.data.email").value("test@example.com"))
                    .andExpect(jsonPath("$.data.phoneNumber").value("9876543210"))
                    .andExpect(jsonPath("$.data.roles[0]").value("CUSTOMER"))
                    .andExpect(jsonPath("$.data.password").doesNotExist())
                    .andExpect(jsonPath("$.data.createdAt").exists())
                    .andExpect(jsonPath("$.data.updatedAt").exists())
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/register - 400 Bad Request on invalid request")
        void testRegisterEndpoint_ValidationError() throws Exception {
            String invalidJson = """
                    {
                      "firstName": "",
                      "lastName": "",
                      "email": "not-an-email",
                      "password": "123",
                      "phoneNumber": "invalid-phone"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.data.email").exists())
                    .andExpect(jsonPath("$.data.firstName").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/register - 409 Conflict on duplicate email")
        void testRegisterEndpoint_DuplicateEmail() throws Exception {
            String requestJson = """
                    {
                      "firstName": "Test",
                      "lastName": "User",
                      "email": "test@example.com",
                      "password": "Test@123",
                      "phoneNumber": "9876543210"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated());

            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Email 'test@example.com' is already registered"));
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
    // ==========================================
    // Login Endpoint Tests
    // ==========================================

    @Nested
    @DisplayName("Login Endpoint (JWT Authentication)")
    class LoginTests {

        private void registerTestUser(String email, String password) {
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Jane")
                    .lastName("Doe")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 200 OK on valid credentials with valid JWT and user info")
        void testLogin_Success() throws Exception {
            registerTestUser("jane.doe@example.com", "Password@123");

            String loginJson = """
                    {
                      "email": "jane.doe@example.com",
                      "password": "Password@123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Login successful"))
                    .andExpect(jsonPath("$.data.accessToken").isString())
                    .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                    .andExpect(jsonPath("$.data.expiresIn").value(jwtService.getExpiration()))
                    .andExpect(jsonPath("$.data.user.id").isNumber())
                    .andExpect(jsonPath("$.data.user.email").value("jane.doe@example.com"))
                    .andExpect(jsonPath("$.data.user.firstName").value("Jane"))
                    .andExpect(jsonPath("$.data.user.lastName").value("Doe"))
                    .andExpect(jsonPath("$.data.user.phoneNumber").value("9876543210"))
                    .andExpect(jsonPath("$.data.user.roles[0]").value("CUSTOMER"))
                    .andExpect(jsonPath("$.data.user.createdAt").exists())
                    .andExpect(jsonPath("$.data.user.updatedAt").exists())
                    // Verify sensitive fields are NEVER exposed
                    .andExpect(jsonPath("$.data.password").doesNotExist())
                    .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                    .andExpect(jsonPath("$.data.user.password").doesNotExist())
                    .andExpect(jsonPath("$.data.user.passwordHash").doesNotExist())
                    .andReturn();

            // Deep JWT token validation
            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            String token = root.path("data").path("accessToken").asText();

            assertThat(token).isNotBlank();
            assertThat(jwtService.validateToken(token)).isTrue();
            assertThat(jwtService.extractUsername(token)).isEqualTo("jane.doe@example.com");
            assertThat(jwtService.extractEmail(token)).isEqualTo("jane.doe@example.com");
            assertThat(jwtService.extractRoles(token)).contains("ROLE_CUSTOMER");
            assertThat(jwtService.isTokenExpired(token)).isFalse();
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 200 OK with email containing mixed casing")
        void testLogin_CaseInsensitiveEmail() throws Exception {
            registerTestUser("case.insensitive@example.com", "Password@123");

            String loginJson = """
                    {
                      "email": "CASE.INSENSITIVE@EXAMPLE.COM",
                      "password": "Password@123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.accessToken").isString())
                    .andExpect(jsonPath("$.data.user.email").value("case.insensitive@example.com"));
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 401 Unauthorized on incorrect password")
        void testLogin_IncorrectPassword() throws Exception {
            registerTestUser("secure.user@example.com", "CorrectPassword123");

            String loginJson = """
                    {
                      "email": "secure.user@example.com",
                      "password": "WrongPassword123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid email or password"))
                    .andExpect(jsonPath("$.data").doesNotExist())
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 401 Unauthorized on unknown email (no email enumeration)")
        void testLogin_UnknownEmail() throws Exception {
            String loginJson = """
                    {
                      "email": "unknown.user@example.com",
                      "password": "AnyPassword123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid email or password"))
                    .andExpect(jsonPath("$.data").doesNotExist());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 400 Bad Request on invalid email format")
        void testLogin_InvalidEmailFormat() throws Exception {
            String invalidJson = """
                    {
                      "email": "not-a-valid-email",
                      "password": "Password@123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.data.email").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 400 Bad Request on missing password")
        void testLogin_MissingPassword() throws Exception {
            String missingPasswordJson = """
                    {
                      "email": "valid.user@example.com",
                      "password": ""
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(missingPasswordJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.data.password").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 400 Bad Request on missing email")
        void testLogin_MissingEmail() throws Exception {
            String missingEmailJson = """
                    {
                      "email": "",
                      "password": "Password@123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(missingEmailJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.data.email").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 400 Bad Request on null fields")
        void testLogin_NullFields() throws Exception {
            String nullFieldsJson = "{}";

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(nullFieldsJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.data.email").exists())
                    .andExpect(jsonPath("$.data.password").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
    // ==========================================
    // JWT Authentication & Security Tests (Step 4.4.4)
    // ==========================================

    @Nested
    @DisplayName("JWT Authentication & Security Protection")
    class JwtSecurityTests {

        private String obtainValidToken(String email, String password) throws Exception {
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Auth")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("GET /api/v1/users - 200 OK with valid JWT on protected endpoint")
        void testProtectedEndpoint_WithValidJwt_Success() throws Exception {
            String token = obtainAdminToken("jwt.success@example.com", "Password@123");

            mockMvc.perform(get("/api/v1/users")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Users fetched successfully"))
                    .andExpect(jsonPath("$.data.content").isArray());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("GET /api/v1/users - 401 Unauthorized with WWW-Authenticate header when Bearer token is invalid")
        void testProtectedEndpoint_WithInvalidJwt_Returns401() throws Exception {
            mockMvc.perform(get("/api/v1/users")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Full authentication is required to access this resource"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("GET /api/v1/users - 401 Unauthorized with WWW-Authenticate header when Authorization header is missing")
        void testProtectedEndpoint_WithMissingJwt_Returns401() throws Exception {
            mockMvc.perform(get("/api/v1/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Full authentication is required to access this resource"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("GET /api/v1/users - 401 Unauthorized with WWW-Authenticate header when Bearer token is empty")
        void testProtectedEndpoint_WithEmptyBearerToken_Returns401() throws Exception {
            mockMvc.perform(get("/api/v1/users")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer ")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Full authentication is required to access this resource"));
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("GET /api/v1/users - 401 Unauthorized with WWW-Authenticate header when scheme is not Bearer")
        void testProtectedEndpoint_WithNonBearerScheme_Returns401() throws Exception {
            mockMvc.perform(get("/api/v1/users")
                            .header(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Full authentication is required to access this resource"));
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/login - 200 OK remains accessible even when request carries an invalid Bearer token")
        void testPublicLogin_WithInvalidJwt_RemainsAccessible() throws Exception {
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Jane")
                    .lastName("Doe")
                    .email("public.login@example.com")
                    .password("Password@123")
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            String loginJson = """
                    {
                      "email": "public.login@example.com",
                      "password": "Password@123"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/login")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer totally.invalid.expired.token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.accessToken").isString());
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }
        @Test
        @DisplayName("POST /api/v1/auth/register - 201 Created remains accessible even when request carries an invalid Bearer token")
        void testPublicRegister_WithInvalidJwt_RemainsAccessible() throws Exception {
            String requestJson = """
                    {
                      "firstName": "Public",
                      "lastName": "User",
                      "email": "public.register@example.com",
                      "password": "Password@123",
                      "phoneNumber": "9876543210"
                    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }                    """;

            mockMvc.perform(post("/api/v1/auth/register")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.expired.token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestJson))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true));
        }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }    }

        // Helper to obtain a JWT for a user with ADMIN role
        private String obtainAdminToken(String email, String password) throws Exception {
            // Register as normal user (CUSTOMER role)
            RegisterRequest registerRequest = RegisterRequest.builder()
                    .firstName("Admin")
                    .lastName("Tester")
                    .email(email)
                    .password(password)
                    .phoneNumber("9876543210")
                    .build();
            userService.register(registerRequest);

            // Assign ADMIN role
            User user = userRepository.findByEmail(email).orElseThrow();
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));
            if (!user.getRoles().contains(adminRole)) {
                user.getRoles().add(adminRole);
                userRepository.save(user);
            }

            // Login to get token
            String loginJson = String.format("""
                    {
                      "email": "%s",
                      "password": "%s"
                    }
                    """, email, password);

            MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isOk())
                    .andReturn();

            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            return root.path("data").path("accessToken").asText();
        }}
