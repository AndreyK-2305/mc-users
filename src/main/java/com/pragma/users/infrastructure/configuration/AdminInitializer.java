package com.pragma.users.infrastructure.configuration;

import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.users.infrastructure.out.jpa.repository.IUserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;

@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "bootstrap.admin.enabled",
        havingValue = "true"
)
public class AdminInitializer implements CommandLineRunner {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${bootstrap.admin.email}")
    private String email;

    @Value("${bootstrap.admin.password}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {

        if (email.isBlank()) {
            throw new IllegalStateException(
                    "Administrator email is required"
            );
        }

        var existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {

            if (!"ADMIN".equals(
                    existingUser.get().getRole().getName()
            )) {
                throw new IllegalStateException(
                        "Administrator email belongs to another role"
                );
            }

            return;
        }

        if (password.isBlank()
                || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Invalid administrator password length"
            );
        }

        RoleEntity role = roleRepository.findByName("ADMIN")
                .orElseThrow(() ->
                        new IllegalStateException("ADMIN role not found")
                );

        UserEntity admin = new UserEntity();

        admin.setName("System");
        admin.setLastName("Administrator");
        admin.setDocumentNumber("0");
        admin.setPhoneNumber("0");
        admin.setBirthDate(LocalDate.of(2000, 1, 1));
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(role);

        userRepository.save(admin);
    }
}