package com.pragma.users;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragma.users.infrastructure.configuration.AdminInitializer;
import com.pragma.users.support.RsaTestKeys;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.password=unused"
})
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class UsersApplicationTests {

    private static final String ENDPOINT = "/users/owners";
    private static final String ROLE_ENDPOINT = "/users/{id}/role";
    private static final String LOGIN_ENDPOINT = "/auth/login";
    private static final String PASSWORD = "TestPassword123";
    private static final String ADMIN_EMAIL = "integration-admin@example.test";
    private static final String ADMIN_PASSWORD = UUID.randomUUID().toString();

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.4");

    @TempDir
    static Path keyDirectory;

    @BeforeAll
    static void writeTestKeys() throws Exception {
        RsaTestKeys keys = RsaTestKeys.generate();
        Files.write(keyDirectory.resolve("private.pem"), keys.privateKey().getContentAsByteArray());
        Files.write(keyDirectory.resolve("public.pem"), keys.publicKey().getContentAsByteArray());
    }

    @DynamicPropertySource
    static void configureAuthentication(DynamicPropertyRegistry registry) {
        registry.add("security.jwt.private-key", () -> keyDirectory.resolve("private.pem").toUri().toString());
        registry.add("security.jwt.public-key", () -> keyDirectory.resolve("public.pem").toUri().toString());
        registry.add("bootstrap.admin.enabled", () -> true);
        registry.add("bootstrap.admin.email", () -> ADMIN_EMAIL);
        registry.add("bootstrap.admin.password", () -> ADMIN_PASSWORD);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AdminInitializer adminInitializer;

    private String createRequest(String email) {
        return """
                {
                    "name": "Carlos",
                    "lastName": "Perez",
                    "documentNumber": "1092000000",
                    "phoneNumber": "+573000000000",
                    "birthDate": "2000-01-10",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, PASSWORD);
    }

    @Test
    void shouldInitializeRoles() {

        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM roles
                WHERE name IN ('ADMIN', 'OWNER', 'EMPLOYEE', 'CUSTOMER')
                """,
                Integer.class
        );

        assertEquals(4, count);
    }

    @Test
    void shouldCreateAndPersistOwner() throws Exception {

        // Arrange
        String email = "integration-owner@test.com";
        String token = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD);

        // Act
        mockMvc.perform(post(ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(email)))
                .andExpect(status().isCreated());

        // Assert
        String role = jdbcTemplate.queryForObject(
                """
                SELECT r.name
                FROM users u
                JOIN roles r ON u.role_id = r.id
                WHERE u.email = ?
                """,
                String.class,
                email
        );

        String storedPassword = jdbcTemplate.queryForObject(
                "SELECT password FROM users WHERE email = ?",
                String.class,
                email
        );

        assertEquals("OWNER", role);
        assertNotNull(storedPassword);
        assertNotEquals(PASSWORD, storedPassword);
        assertTrue(passwordEncoder.matches(PASSWORD, storedPassword));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        // Arrange
        String email = "duplicate-owner@test.com";
        String request = createRequest(email);
        String token = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD);

        mockMvc.perform(post(ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                email
        );

        assertEquals(1, count);
    }

    @Test
    void shouldReturnRoleForPersistedOwner() throws Exception {
        // Arrange
        String email = "role-lookup-owner@test.com";
        String token = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD);
        mockMvc.perform(post(ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(email)))
                .andExpect(status().isCreated());

        Long userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                Long.class,
                email
        );
        assertNotNull(userId);

        // Act & Assert
        mockMvc.perform(get(ROLE_ENDPOINT, userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OWNER"));
    }

    @Test
    void shouldReturnNotFoundForMissingUser() throws Exception {
        // Arrange
        Long userId = Long.MAX_VALUE;
        String token = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD);

        // Act & Assert
        mockMvc.perform(get(ROLE_ENDPOINT, userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void shouldReturnValidRs256TokenForAdministratorLogin() throws Exception {
        Long adminId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?", Long.class, ADMIN_EMAIL
        );

        String token = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD);
        Jwt jwt = jwtDecoder.decode(token);

        assertNotNull(adminId);
        assertEquals(adminId.toString(), jwt.getSubject());
        assertEquals("ADMIN", jwt.getClaimAsString("role"));
        assertEquals("RS256", jwt.getHeaders().get("alg"));
        assertEquals("mc-users", jwt.getClaimAsString("iss"));
        assertEquals(1800, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
        assertTrue(jwt.getAudience().contains("food-court"));
    }

    @Test
    void shouldReturnSameUnauthorizedResponseForWrongPasswordAndUnknownEmail() throws Exception {
        String wrongPassword = UUID.randomUUID().toString();

        MvcResult wrongPasswordResponse = expectRejectedLogin(ADMIN_EMAIL, wrongPassword);
        MvcResult unknownEmailResponse = expectRejectedLogin("missing-user@example.test", wrongPassword);

        assertEquals(
                objectMapper.readTree(wrongPasswordResponse.getResponse().getContentAsByteArray()),
                objectMapper.readTree(unknownEmailResponse.getResponse().getContentAsByteArray())
        );
    }

    @Test
    void shouldReturnBadRequestForInvalidLogin() throws Exception {
        mockMvc.perform(loginRequest("invalid-email", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void shouldRequireBearerTokenForOwnerCreation() throws Exception {
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("unauthenticated-owner@example.test")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));
    }

    @Test
    void shouldRequireBearerTokenForRoleLookup() throws Exception {
        mockMvc.perform(get(ROLE_ENDPOINT, 1L))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"OWNER", "EMPLOYEE", "CUSTOMER"})
    void shouldDenyProtectedRequestsForNonAdminRole(String role) throws Exception {
        String email = "integration-" + role.toLowerCase(Locale.ROOT) + "@example.test";
        String password = UUID.randomUUID().toString();
        int inserted = jdbcTemplate.update("""
                        INSERT INTO users (name, last_name, document_number, phone_number,
                                           birth_date, email, password, role_id)
                        SELECT 'Test', 'User', '1092000001', '+573000000001',
                               '2000-01-01', ?, ?, id
                        FROM roles WHERE name = ?
                        """, email, passwordEncoder.encode(password), role);
        assertEquals(1, inserted);
        String token = loginAs(email, password);
        assertEquals(role, jwtDecoder.decode(token).getClaimAsString("role"));

        mockMvc.perform(post(ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest("forbidden-owner@example.test")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get(ROLE_ENDPOINT, 1L)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectTamperedBearerToken() throws Exception {
        String token = loginAs(ADMIN_EMAIL, ADMIN_PASSWORD);
        int signatureStart = token.lastIndexOf('.') + 1;
        char replacement = token.charAt(signatureStart) == 'A' ? 'B' : 'A';
        String tamperedToken = token.substring(0, signatureStart)
                + replacement + token.substring(signatureStart + 1);

        mockMvc.perform(get(ROLE_ENDPOINT, 1L)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tamperedToken)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldStoreInitialAdminWithBcryptAndKeepItUnchangedOnRerun() throws Exception {
        String passwordQuery = "SELECT password FROM users WHERE email = ?";
        String originalHash = jdbcTemplate.queryForObject(passwordQuery, String.class, ADMIN_EMAIL);
        assertNotNull(originalHash);
        assertFalse(ADMIN_PASSWORD.equals(originalHash));
        assertTrue(passwordEncoder.matches(ADMIN_PASSWORD, originalHash));
        String role = jdbcTemplate.queryForObject("""
                        SELECT r.name FROM users u JOIN roles r ON r.id = u.role_id WHERE u.email = ?
                        """, String.class, ADMIN_EMAIL);
        assertEquals("ADMIN", role);

        adminInitializer.run();

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, ADMIN_EMAIL
        );
        assertEquals(1, count);
        String savedHash = jdbcTemplate.queryForObject(passwordQuery, String.class, ADMIN_EMAIL);
        assertTrue(originalHash.equals(savedHash));
    }

    private String loginAs(String email, String password) throws Exception {
        MvcResult response = mockMvc.perform(loginRequest(email, password))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        return objectMapper.readTree(response.getResponse().getContentAsByteArray())
                .get("token").asText();
    }

    private MvcResult expectRejectedLogin(String email, String password) throws Exception {
        return mockMvc.perform(loginRequest(email, password))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andReturn();
    }

    private MockHttpServletRequestBuilder loginRequest(String email, String password) throws Exception {
        return post(LOGIN_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Map.of("email", email, "password", password)));
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
