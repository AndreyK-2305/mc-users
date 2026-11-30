package com.pragma.users;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.datasource.password=unused"
})
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class UsersApplicationTests {

    private static final String ENDPOINT = "/users/owners";
    private static final String CUSTOMER_ENDPOINT = "/users/customers";
    private static final String ROLE_ENDPOINT = "/users/{id}/role";
    private static final String LOGIN_ENDPOINT = "/auth/login";
    private static final String PASSWORD = "TestPassword123";
    private static final String ADMIN_EMAIL = "integration-admin@example.test";
    private static final String ADMIN_PASSWORD = UUID.randomUUID().toString();
    private static final String INTERNAL_SERVICE_TOKEN = UUID.randomUUID().toString();
    private static final String CUSTOMER_CONTACT_ENDPOINT =
            "/internal/customers/{customerId}/contact";

    private static final String CUSTOMER_CONTACT_TOKEN =
            UUID.randomUUID().toString();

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
        registry.add("internal.service-token", () -> INTERNAL_SERVICE_TOKEN);
        registry.add(
                "internal.customer-contact-token",
                () -> CUSTOMER_CONTACT_TOKEN
        );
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

    @Test
    void shouldRegisterCustomerAndIssueCustomerJwtOnLogin() throws Exception {
        ObjectNode request = customerRequest();
        String email = request.path("email").asText();
        String password = request.path("password").asText();

        mockMvc.perform(registerCustomer(request))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        var customer = jdbcTemplate.queryForMap("""
                SELECT u.id, u.birth_date, u.enabled, u.password, r.name AS role_name
                FROM users u JOIN roles r ON r.id = u.role_id WHERE u.email = ?
                """, email);
        assertEquals("CUSTOMER", customer.get("role_name"));
        assertNull(customer.get("birth_date"));
        assertEquals(Boolean.TRUE, customer.get("enabled"));
        String storedPassword = (String) customer.get("password");
        assertTrue(storedPassword != null && !storedPassword.equals(password)
                && passwordEncoder.matches(password, storedPassword));

        Jwt jwt = jwtDecoder.decode(loginAs(email, password));
        assertEquals("CUSTOMER", jwt.getClaimAsString("role"));
        assertEquals(customer.get("id").toString(), jwt.getSubject());
        assertEquals("RS256", jwt.getHeaders().get("alg"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "OWNER", "EMPLOYEE", "MISSING"})
    void shouldRejectRegistrationWhenRoleIdDoesNotIdentifyCustomer(String role) throws Exception {
        long roleId = "MISSING".equals(role) ? Long.MAX_VALUE : roleId(role);
        ObjectNode request = customerRequest().put("roleId", roleId);

        mockMvc.perform(registerCustomer(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("roleId must identify the CUSTOMER role"));

        assertEquals(0, countUsersByEmail(request.path("email").asText()));
    }

    @Test
    void shouldReturnConflictForDuplicateCustomerEmail() throws Exception {
        ObjectNode request = customerRequest();
        mockMvc.perform(registerCustomer(request)).andExpect(status().isCreated());

        mockMvc.perform(registerCustomer(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exist"));

        assertEquals(1, countUsersByEmail(request.path("email").asText()));
    }

    @Test
    void shouldCreateOnlyOneCustomerWhenRegistrationsRaceForSameEmail() throws Exception {
        ObjectNode request = customerRequest();
        var first = registerCustomer(request);
        var second = registerCustomer(request);
        CyclicBarrier start = new CyclicBarrier(2);
        try (var threads = Executors.newFixedThreadPool(2)) {
            var a = threads.submit(() -> {
                start.await(10, TimeUnit.SECONDS);
                return mockMvc.perform(first).andReturn();
            });
            var b = threads.submit(() -> {
                start.await(10, TimeUnit.SECONDS);
                return mockMvc.perform(second).andReturn();
            });
            List<MvcResult> results = List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS));
            assertEquals(List.of(201, 409), results.stream().map(result -> result.getResponse().getStatus()).sorted().toList());
            MvcResult conflict = results.stream().filter(result -> result.getResponse().getStatus() == 409)
                    .findFirst().orElseThrow();
            assertEquals("Email already exist", objectMapper.readTree(conflict.getResponse().getContentAsByteArray())
                    .path("message").asText());
        }
        assertEquals(1, countUsersByEmail(request.path("email").asText()));
    }

    @Test
    void shouldIgnoreServerManagedFieldsWhenRegisteringCustomer() throws Exception {
        Long administratorId = jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, ADMIN_EMAIL);
        ObjectNode request = customerRequest()
                .put("id", administratorId)
                .put("enabled", false)
                .put("birthDate", "2020-01-01");
        request.putObject("role").put("id", roleId("ADMIN")).put("name", "ADMIN");

        mockMvc.perform(registerCustomer(request)).andExpect(status().isCreated());

        var account = jdbcTemplate.queryForMap("""
                SELECT u.id, u.enabled, u.birth_date, r.name AS role_name
                FROM users u JOIN roles r ON u.role_id = r.id WHERE u.email = ?
                """, request.path("email").asText());
        assertNotEquals(administratorId, account.get("id"));
        assertEquals("CUSTOMER", account.get("role_name"));
        assertEquals(Boolean.TRUE, account.get("enabled"));
        assertNull(account.get("birth_date"));
    }

    @Test
    void shouldDenyAdminAndOwnerOperationsToNewCustomer() throws Exception {
        ObjectNode request = customerRequest();
        mockMvc.perform(registerCustomer(request)).andExpect(status().isCreated());
        String token = loginAs(request.path("email").asText(), request.path("password").asText());

        mockMvc.perform(post(ENDPOINT).header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(createRequest("attempted-owner@example.test")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(ROLE_ENDPOINT, 1L).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/internal/employees").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .header("X-Service-Token", INTERNAL_SERVICE_TOKEN)
                        .header("Idempotency-Key", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerRequest().put("restaurantId", 1L).put("roleId", roleId("EMPLOYEE")).toString()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/internal/employees/1/activate").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .header("X-Service-Token", INTERNAL_SERVICE_TOKEN)
                        .header("Idempotency-Key", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"restaurantId\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDescribeCustomerRegistrationAsPublicInOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/users/customers'].post.security").isEmpty())
                .andExpect(jsonPath("$.paths['/users/customers'].post.responses['201'].content").doesNotExist())
                .andExpect(jsonPath("$.paths['/users/customers'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/users/customers'].post.responses['409']").exists())
                .andExpect(jsonPath("$.components.schemas.CustomerRequestDto.properties.roleId.type").value("integer"))
                .andExpect(jsonPath("$.components.schemas.CustomerRequestDto.properties.password.writeOnly").value(true))
                .andExpect(jsonPath("$.paths['/users/owners'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/users/{id}/role'].get.security[0].bearerAuth").isArray());
    }

    private ObjectNode customerRequest() {
        return objectMapper.createObjectNode()
                .put("name", "Daniel")
                .put("lastName", "Rodriguez")
                .put("documentNumber", "1092000000")
                .put("phoneNumber", "+573000000000")
                .put("email", UUID.randomUUID() + "@example.test")
                .put("roleId", roleId("CUSTOMER"))
                .put("password", UUID.randomUUID().toString());
    }

    private MockHttpServletRequestBuilder registerCustomer(ObjectNode request) {
        return post(CUSTOMER_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(request.toString());
    }

    private long roleId(String name) {
        return jdbcTemplate.queryForObject("SELECT id FROM roles WHERE name = ?", Long.class, name);
    }

    private int countUsersByEmail(String email) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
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

    @ParameterizedTest
    @ValueSource(strings = {
            "3001234567",
            "+573001234567"
    })
    void shouldRetrievePersistedCustomerContact(
            String phoneNumber
    ) throws Exception {

        // Arrange
        ObjectNode request = customerRequest()
                .put("phoneNumber", phoneNumber);

        String email = request.path("email").asText();

        mockMvc.perform(registerCustomer(request))
                .andExpect(status().isCreated());

        Long customerId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                Long.class,
                email
        );

        assertNotNull(customerId);

        Map<String, Object> originalCustomer =
                jdbcTemplate.queryForMap(
                        "SELECT * FROM users WHERE id = ?",
                        customerId
                );

        // Act & Assert
        mockMvc.perform(
                        get(CUSTOMER_CONTACT_ENDPOINT, customerId)
                                .header(
                                        "X-Service-Token",
                                        CUSTOMER_CONTACT_TOKEN
                                )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.phoneNumber").value(phoneNumber))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(header().string(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                ));

        Map<String, Object> storedCustomer =
                jdbcTemplate.queryForMap(
                        "SELECT * FROM users WHERE id = ?",
                        customerId
                );

        assertEquals(originalCustomer, storedCustomer);
    }

    @Test
    void shouldNotReturnContactForDisabledCustomer()
            throws Exception {

        // Arrange
        ObjectNode request = customerRequest();

        mockMvc.perform(registerCustomer(request))
                .andExpect(status().isCreated());

        Long customerId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                Long.class,
                request.path("email").asText()
        );

        assertNotNull(customerId);

        jdbcTemplate.update(
                "UPDATE users SET enabled = false WHERE id = ?",
                customerId
        );

        // Act & Assert
        mockMvc.perform(
                        get(CUSTOMER_CONTACT_ENDPOINT, customerId)
                                .header(
                                        "X-Service-Token",
                                        CUSTOMER_CONTACT_TOKEN
                                )
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "User not found"
                ))
                .andExpect(jsonPath("$.phoneNumber").doesNotExist());
    }

    private Long createContactTestUser(
            String role,
            String email
    ) {

        int inserted = jdbcTemplate.update("""
            INSERT INTO users (
                name,
                last_name,
                document_number,
                phone_number,
                birth_date,
                email,
                password,
                role_id,
                enabled
            )
            VALUES (
                'Test',
                'User',
                '1092000001',
                '+573001234567',
                '2000-01-01',
                ?, ?, ?, true
            )
            """,
                email,
                passwordEncoder.encode(PASSWORD),
                roleId(role)
        );

        assertEquals(1, inserted);

        Long userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                Long.class,
                email
        );

        assertNotNull(userId);

        return userId;
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ADMIN",
            "OWNER",
            "EMPLOYEE"
    })
    void shouldNotReturnContactForNonCustomerRole(
            String role
    ) throws Exception {

        // Arrange
        Long userId;

        if ("ADMIN".equals(role)) {

            userId = jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE email = ?",
                    Long.class,
                    ADMIN_EMAIL
            );

        } else {

            userId = createContactTestUser(
                    role,
                    UUID.randomUUID() + "@example.test"
            );
        }

        assertNotNull(userId);

        // Act & Assert
        mockMvc.perform(
                        get(CUSTOMER_CONTACT_ENDPOINT, userId)
                                .header(
                                        "X-Service-Token",
                                        CUSTOMER_CONTACT_TOKEN
                                )
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "User not found"
                ))
                .andExpect(jsonPath("$.phoneNumber").doesNotExist());
    }

    @Test
    void shouldReturnNotFoundForMissingCustomer()
            throws Exception {

        mockMvc.perform(
                        get(CUSTOMER_CONTACT_ENDPOINT, Long.MAX_VALUE)
                                .header(
                                        "X-Service-Token",
                                        CUSTOMER_CONTACT_TOKEN
                                )
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "User not found"
                ));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ADMIN",
            "OWNER",
            "EMPLOYEE",
            "CUSTOMER"
    })
    void shouldRejectValidJwtWithoutContactToken(
            String role
    ) throws Exception {

        // Arrange
        String token;

        if ("ADMIN".equals(role)) {

            token = loginAs(
                    ADMIN_EMAIL,
                    ADMIN_PASSWORD
            );

        } else {

            String email =
                    UUID.randomUUID() + "@example.test";

            createContactTestUser(role, email);

            token = loginAs(email, PASSWORD);
        }

        assertEquals(
                role,
                jwtDecoder.decode(token).getClaimAsString("role")
        );

        // Act & Assert
        mockMvc.perform(
                        get(CUSTOMER_CONTACT_ENDPOINT, 1L)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearer(token)
                                )
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldNotAllowContactTokenForEmployeeOperations()
            throws Exception {

        // Arrange
        String email =
                UUID.randomUUID() + "@example.test";

        createContactTestUser("OWNER", email);

        String token = loginAs(email, PASSWORD);

        // Act & Assert
        mockMvc.perform(
                        post("/internal/employees")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearer(token)
                                )
                                .header(
                                        "X-Service-Token",
                                        CUSTOMER_CONTACT_TOKEN
                                )
                                .header(
                                        "Idempotency-Key",
                                        UUID.randomUUID().toString()
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isForbidden());

        mockMvc.perform(
                        post("/internal/employees/1/activate")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearer(token)
                                )
                                .header(
                                        "X-Service-Token",
                                        CUSTOMER_CONTACT_TOKEN
                                )
                                .header(
                                        "Idempotency-Key",
                                        UUID.randomUUID().toString()
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"restaurantId\":1}")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDocumentCustomerContactSecurity()
            throws Exception {

        String operation =
                "$.paths['/internal/customers/{customerId}/contact'].get";

        String securityScheme =
                "$.components.securitySchemes.customerContactToken";

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())

                .andExpect(jsonPath(
                        securityScheme + ".type"
                ).value("apiKey"))

                .andExpect(jsonPath(
                        securityScheme + ".in"
                ).value("header"))

                .andExpect(jsonPath(
                        securityScheme + ".name"
                ).value("X-Service-Token"))

                .andExpect(jsonPath(
                        operation + ".security[0].customerContactToken"
                ).isArray())

                .andExpect(jsonPath(
                        operation + ".security.length()"
                ).value(1))

                .andExpect(jsonPath(
                        operation + ".security[0].bearerAuth"
                ).doesNotExist())

                .andExpect(jsonPath(
                        operation + ".parameters[0].name"
                ).value("customerId"))

                .andExpect(jsonPath(
                        operation + ".parameters[0].in"
                ).value("path"))

                .andExpect(jsonPath(
                        operation + ".parameters[0].required"
                ).value(true))

                .andExpect(jsonPath(
                        operation + ".responses['200']"
                ).exists())

                .andExpect(jsonPath(
                        operation + ".responses['400']"
                ).exists())

                .andExpect(jsonPath(
                        operation + ".responses['401']"
                ).exists())

                .andExpect(jsonPath(
                        operation + ".responses['404']"
                ).exists());
    }
}
