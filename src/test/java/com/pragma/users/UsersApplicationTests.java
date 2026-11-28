package com.pragma.users;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.datasource.password=unused"
})
@AutoConfigureMockMvc
class UsersApplicationTests {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.4");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String ENDPOINT = "/users/owners";
    private static final String ROLE_ENDPOINT = "/users/{id}/role";
    private static final String PASSWORD = "TestPassword123";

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

        // Act
        mockMvc.perform(post(ENDPOINT)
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

        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        // Act & Assert
        mockMvc.perform(post(ENDPOINT)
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
        mockMvc.perform(post(ENDPOINT)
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
        mockMvc.perform(get(ROLE_ENDPOINT, userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OWNER"));
    }

    @Test
    void shouldReturnNotFoundForMissingUser() throws Exception {
        // Arrange
        Long userId = Long.MAX_VALUE;

        // Act & Assert
        mockMvc.perform(get(ROLE_ENDPOINT, userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }
}