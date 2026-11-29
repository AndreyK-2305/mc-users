package com.pragma.users;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pragma.users.support.RsaTestKeys;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = {"spring.datasource.password=unused", "bootstrap.admin.enabled=false"})
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class EmployeeEndpointIntegrationTest {

    private static final String ENDPOINT = "/internal/employees";
    private static final String SERVICE_TOKEN = UUID.randomUUID().toString();
    private static final long RESTAURANT_ID = 17L;

    @Container
    @ServiceConnection
    static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @TempDir
    static Path keysDirectory;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String ownerToken;
    private long ownerId;
    private long employeeRoleId;

    @BeforeAll
    static void generateKeys() throws Exception {
        RsaTestKeys keys = RsaTestKeys.generate();
        Files.write(keysDirectory.resolve("private.pem"), keys.privateKey().getContentAsByteArray());
        Files.write(keysDirectory.resolve("public.pem"), keys.publicKey().getContentAsByteArray());
    }

    @DynamicPropertySource
    static void configureAuthentication(DynamicPropertyRegistry registry) {
        registry.add("security.jwt.private-key", () -> keysDirectory.resolve("private.pem").toUri().toString());
        registry.add("security.jwt.public-key", () -> keysDirectory.resolve("public.pem").toUri().toString());
        registry.add("internal.service-token", () -> SERVICE_TOKEN);
    }

    @BeforeEach
    void createOwner() throws Exception {
        Session owner = loginAsRole("OWNER");
        ownerToken = owner.token();
        ownerId = owner.userId();
        employeeRoleId = roleId("EMPLOYEE");
    }

    @Test
    void shouldCreateDisabledEmployeeAndEnableLoginOnlyAfterIdempotentActivation() throws Exception {
        UUID key = UUID.randomUUID();
        ObjectNode body = employeeRequest();
        MvcResult creation = mvc.perform(create(body, key))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn();
        long employeeId = employeeId(creation);
        String email = body.path("email").asText();
        String password = body.path("password").asText();

        assertEquals(employeeRoleId, jdbc.queryForObject(
                "SELECT role_id FROM users WHERE id = ?", Long.class, employeeId));
        assertEquals(Boolean.FALSE, jdbc.queryForObject(
                "SELECT enabled FROM users WHERE id = ?", Boolean.class, employeeId));
        assertNull(jdbc.queryForObject("SELECT birth_date FROM users WHERE id = ?", java.sql.Date.class, employeeId));
        String storedPassword = jdbc.queryForObject("SELECT password FROM users WHERE id = ?", String.class, employeeId);
        assertTrue(storedPassword != null && !storedPassword.equals(password)
                && passwordEncoder.matches(password, storedPassword));
        assertEquals(1, jdbc.queryForObject("""
                SELECT COUNT(*) FROM employee_creation_operations
                WHERE operation_id = ? AND owner_id = ? AND restaurant_id = ? AND employee_id = ?
                """, Integer.class, key.toString(), ownerId, RESTAURANT_ID, employeeId));

        mvc.perform(login(email, password))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"))
                .andExpect(jsonPath("$.token").doesNotExist());
        mvc.perform(create(body, key))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(employeeId));

        mvc.perform(activate(employeeId, key, RESTAURANT_ID)).andExpect(status().isNoContent());
        mvc.perform(activate(employeeId, key, RESTAURANT_ID)).andExpect(status().isNoContent());
        mvc.perform(create(body, key))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(employeeId));

        assertEquals(Boolean.TRUE, jdbc.queryForObject(
                "SELECT enabled FROM users WHERE id = ?", Boolean.class, employeeId));
        mvc.perform(login(email, password))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"restaurantId", "name", "lastName", "documentNumber", "phoneNumber", "email", "roleId", "password"})
    void shouldRequireEveryCreationField(String field) throws Exception {
        ObjectNode body = employeeRequest();
        body.remove(field);

        mvc.perform(create(body, UUID.randomUUID())).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"OWNER", "ADMIN", "CUSTOMER", "MISSING"})
    void shouldRequireRoleIdToIdentifyEmployee(String role) throws Exception {
        long invalidRoleId = "MISSING".equals(role) ? Long.MAX_VALUE : roleId(role);
        ObjectNode body = employeeRequest().put("roleId", invalidRoleId);

        mvc.perform(create(body, UUID.randomUUID()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("roleId must identify the EMPLOYEE role"));
        assertEquals(0, countUsers(body.path("email").asText()));
    }

    @Test
    void shouldRejectMalformedOrMissingOperationKeyAndOwnerInBody() throws Exception {
        ObjectNode body = employeeRequest();
        mvc.perform(withCredentials(post(ENDPOINT), ownerToken, SERVICE_TOKEN)
                        .header("Idempotency-Key", "1-1-1-1-1").content(body.toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(withCredentials(post(ENDPOINT), ownerToken, SERVICE_TOKEN).content(body.toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(create(body.put("ownerId", ownerId), UUID.randomUUID()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRequireBothCredentialsForBothEndpoints() throws Exception {
        ObjectNode body = employeeRequest();
        UUID key = UUID.randomUUID();
        String activation = activationBody(RESTAURANT_ID).toString();
        mvc.perform(withCredentials(post(ENDPOINT), null, SERVICE_TOKEN)
                        .header("Idempotency-Key", key).content(body.toString()))
                .andExpect(status().isUnauthorized());
        mvc.perform(withCredentials(post(ENDPOINT + "/1/activate"), null, SERVICE_TOKEN)
                        .header("Idempotency-Key", key).content(activation))
                .andExpect(status().isUnauthorized());
        mvc.perform(withCredentials(post(ENDPOINT), ownerToken, null)
                        .header("Idempotency-Key", key).content(body.toString()))
                .andExpect(status().isForbidden());
        mvc.perform(withCredentials(post(ENDPOINT + "/1/activate"), ownerToken, null)
                        .header("Idempotency-Key", key).content(activation))
                .andExpect(status().isForbidden());
        mvc.perform(withCredentials(post(ENDPOINT), ownerToken, UUID.randomUUID().toString())
                        .header("Idempotency-Key", key).content(body.toString()))
                .andExpect(status().isForbidden());
        mvc.perform(create(body, key).header("X-Service-Token", SERVICE_TOKEN))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "EMPLOYEE", "CUSTOMER"})
    void shouldRejectNonOwnerEvenWithServiceCredential(String role) throws Exception {
        String otherToken = loginAsRole(role).token();
        UUID key = UUID.randomUUID();
        mvc.perform(withCredentials(post(ENDPOINT), otherToken, SERVICE_TOKEN)
                        .header("Idempotency-Key", key).content(employeeRequest().toString()))
                .andExpect(status().isForbidden());
        mvc.perform(withCredentials(post(ENDPOINT + "/1/activate"), otherToken, SERVICE_TOKEN)
                        .header("Idempotency-Key", key).content(activationBody(RESTAURANT_ID).toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectActivationWhenAnyBindingDiffers() throws Exception {
        UUID key = UUID.randomUUID();
        long employeeId = employeeId(mvc.perform(create(employeeRequest(), key))
                .andExpect(status().isCreated()).andReturn());
        String anotherOwner = loginAsRole("OWNER").token();

        mvc.perform(activate(employeeId, UUID.randomUUID(), RESTAURANT_ID)).andExpect(status().isNotFound());
        mvc.perform(activate(employeeId, key, RESTAURANT_ID + 1)).andExpect(status().isConflict());
        mvc.perform(activate(employeeId + 1, key, RESTAURANT_ID)).andExpect(status().isConflict());
        mvc.perform(withCredentials(post(ENDPOINT + "/{id}/activate", employeeId), anotherOwner, SERVICE_TOKEN)
                        .header("Idempotency-Key", key).content(activationBody(RESTAURANT_ID).toString()))
                .andExpect(status().isConflict());
        mvc.perform(activate(employeeId, key, RESTAURANT_ID)
                        .content(activationBody(RESTAURANT_ID).put("ownerId", ownerId).toString()))
                .andExpect(status().isBadRequest());
        assertEquals(Boolean.FALSE, jdbc.queryForObject(
                "SELECT enabled FROM users WHERE id = ?", Boolean.class, employeeId));
    }

    @Test
    void shouldRejectReusedKeyWithDifferentPayloadOrEmailWithAnotherKey() throws Exception {
        ObjectNode body = employeeRequest();
        UUID key = UUID.randomUUID();
        mvc.perform(create(body, key)).andExpect(status().isCreated());

        mvc.perform(create(body.deepCopy().put("name", "Different"), key)).andExpect(status().isConflict());
        mvc.perform(create(body.deepCopy().put("password", UUID.randomUUID().toString()), key))
                .andExpect(status().isConflict());
        mvc.perform(create(body.deepCopy().put("restaurantId", RESTAURANT_ID + 1), key))
                .andExpect(status().isConflict());
        mvc.perform(create(body, UUID.randomUUID()))
                .andExpect(status().isConflict());
        assertEquals(1, countUsers(body.path("email").asText()));
    }

    @Test
    void shouldReturnSameEmployeeForConcurrentEquivalentRequests() throws Exception {
        ObjectNode body = employeeRequest();
        UUID key = UUID.randomUUID();

        List<MvcResult> results = race(create(body, key), create(body, key));

        assertEquals(List.of(200, 201), statuses(results));
        assertEquals(employeeId(results.get(0)), employeeId(results.get(1)));
        assertEquals(1, countUsers(body.path("email").asText()));
        assertEquals(1, countOperations(key));
    }

    @Test
    void shouldRollbackLosingEmployeeWhenDifferentRequestsRaceForSameKey() throws Exception {
        UUID key = UUID.randomUUID();
        ObjectNode first = employeeRequest();
        ObjectNode second = employeeRequest();

        List<MvcResult> results = race(create(first, key), create(second, key));

        assertEquals(List.of(201, 409), statuses(results));
        assertEquals(1, countUsers(first.path("email").asText()) + countUsers(second.path("email").asText()));
        assertEquals(1, countOperations(key));
    }

    @Test
    void shouldRejectConcurrentDuplicateEmailWithDifferentOperationKeys() throws Exception {
        ObjectNode body = employeeRequest();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();

        assertEquals(List.of(201, 409), statuses(race(create(body, first), create(body, second))));
        assertEquals(1, countUsers(body.path("email").asText()));
        assertEquals(1, countOperations(first) + countOperations(second));
    }

    @Test
    void shouldPublishBothCredentialsAsOneOpenApiRequirement() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.internalServiceToken.name").value("X-Service-Token"))
                .andExpect(jsonPath("$.paths['/internal/employees'].post.security.length()").value(1))
                .andExpect(jsonPath("$.paths['/internal/employees'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/internal/employees'].post.security[0].internalServiceToken").isArray())
                .andExpect(jsonPath("$.paths['/internal/employees/{employeeId}/activate'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/internal/employees/{employeeId}/activate'].post.security[0].internalServiceToken").isArray());
    }

    private ObjectNode employeeRequest() {
        return json.createObjectNode()
                .put("restaurantId", RESTAURANT_ID)
                .put("name", "Carlos")
                .put("lastName", "Perez")
                .put("documentNumber", "1092000000")
                .put("phoneNumber", "+573000000000")
                .put("email", UUID.randomUUID() + "@example.test")
                .put("roleId", employeeRoleId)
                .put("password", UUID.randomUUID().toString());
    }

    private ObjectNode activationBody(long restaurantId) {
        return json.createObjectNode().put("restaurantId", restaurantId);
    }

    private MockHttpServletRequestBuilder create(ObjectNode request, UUID key) {
        return withCredentials(post(ENDPOINT), ownerToken, SERVICE_TOKEN)
                .header("Idempotency-Key", key).content(request.toString());
    }

    private MockHttpServletRequestBuilder activate(long employeeId, UUID key, long restaurantId) {
        return withCredentials(post(ENDPOINT + "/{id}/activate", employeeId), ownerToken, SERVICE_TOKEN)
                .header("Idempotency-Key", key).content(activationBody(restaurantId).toString());
    }

    private MockHttpServletRequestBuilder withCredentials(MockHttpServletRequestBuilder request, String jwt, String serviceToken) {
        if (jwt != null) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt);
        }
        if (serviceToken != null) {
            request.header("X-Service-Token", serviceToken);
        }
        return request.contentType(MediaType.APPLICATION_JSON);
    }

    private Session loginAsRole(String role) throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        String password = UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO users (name, last_name, document_number, phone_number, birth_date, email, password, role_id)
                VALUES ('Sample', 'Account', '1234', '+5712345', '2000-01-01', ?, ?, ?)
                """, email, passwordEncoder.encode(password), roleId(role));
        Long userId = jdbc.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
        MvcResult response = mvc.perform(login(email, password)).andExpect(status().isOk()).andReturn();
        return new Session(userId, json.readTree(response.getResponse().getContentAsByteArray()).path("token").asText());
    }

    private MockHttpServletRequestBuilder login(String email, String password) {
        return post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.createObjectNode().put("email", email).put("password", password).toString());
    }

    private long employeeId(MvcResult result) throws Exception {
        long id = json.readTree(result.getResponse().getContentAsByteArray()).path("employeeId").asLong();
        assertTrue(id > 0);
        return id;
    }

    private long roleId(String role) {
        return jdbc.queryForObject("SELECT id FROM roles WHERE name = ?", Long.class, role);
    }

    private int countUsers(String email) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
    }

    private int countOperations(UUID key) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM employee_creation_operations WHERE operation_id = ?",
                Integer.class, key.toString());
    }

    private List<MvcResult> race(MockHttpServletRequestBuilder first, MockHttpServletRequestBuilder second) throws Exception {
        CyclicBarrier start = new CyclicBarrier(2);
        try (var threads = Executors.newFixedThreadPool(2)) {
            var a = threads.submit(() -> {
                start.await(10, TimeUnit.SECONDS);
                return mvc.perform(first).andReturn();
            });
            var b = threads.submit(() -> {
                start.await(10, TimeUnit.SECONDS);
                return mvc.perform(second).andReturn();
            });
            return List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS));
        }
    }

    private List<Integer> statuses(List<MvcResult> results) {
        return results.stream().map(result -> result.getResponse().getStatus()).sorted().toList();
    }

    private record Session(long userId, String token) {
    }
}
