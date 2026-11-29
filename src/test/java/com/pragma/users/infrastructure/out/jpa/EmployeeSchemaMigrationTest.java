package com.pragma.users.infrastructure.out.jpa;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class EmployeeSchemaMigrationTest {

    @Container
    static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @Test
    void shouldMigrateLegacyUsersWithoutOverwritingTheirDataOrReenablingDisabledAccounts() {
        var dataSource = new DriverManagerDataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V1__users_schema.sql")).execute(dataSource);
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        var passwords = new BCryptPasswordEncoder();
        String originalHash = passwords.encode(UUID.randomUUID().toString());
        List<String> roles = List.of("ADMIN", "OWNER", "EMPLOYEE", "CUSTOMER");
        String legacyDate = "1990-02-03";
        for (String role : roles) {
            jdbc.update("INSERT INTO roles (name, description) VALUES (?, ?)", role, role);
            jdbc.update("""
                    INSERT INTO users (name, last_name, document_number, phone_number, birth_date, email, password, role_id)
                    SELECT 'Legacy', 'Account', '1234', '+5712345', ?, ?, ?, id FROM roles WHERE name = ?
                    """, legacyDate, role + "@example.test", originalHash, role);
        }

        Flyway flyway = Flyway.configure().dataSource(dataSource).baselineOnMigrate(true).load();
        assertEquals(2, flyway.migrate().migrationsExecuted);

        for (int i = 0; i < roles.size(); i++) {
            String role = roles.get(i);
            long id = i + 1L;
            var user = jdbc.queryForMap("""
                    SELECT u.email, u.birth_date, u.password, u.enabled, r.name AS role_name
                    FROM users u JOIN roles r ON u.role_id = r.id WHERE u.id = ?
                    """, id);
            assertEquals(role + "@example.test", user.get("email"));
            assertEquals(LocalDate.parse(legacyDate), ((java.sql.Date) user.get("birth_date")).toLocalDate());
            assertTrue(originalHash.equals(user.get("password")));
            assertEquals(Boolean.TRUE, user.get("enabled"));
            assertEquals(role, user.get("role_name"));
        }
        assertEquals(4, jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM employee_creation_operations", Integer.class));

        jdbc.update("UPDATE users SET enabled = false, birth_date = NULL WHERE email = ?", "EMPLOYEE@example.test");
        assertEquals(0, flyway.migrate().migrationsExecuted);
        assertEquals(Boolean.FALSE, jdbc.queryForObject(
                "SELECT enabled FROM users WHERE email = ?", Boolean.class, "EMPLOYEE@example.test"));
    }
}
