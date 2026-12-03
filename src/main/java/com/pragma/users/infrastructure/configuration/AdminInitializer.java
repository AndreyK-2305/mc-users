package com.pragma.users.infrastructure.configuration;

import com.pragma.users.application.constants.ValidationConstants;
import com.pragma.users.infrastructure.constants.BootstrapConstants;
import com.pragma.users.infrastructure.constants.InfrastructureErrorMessages;
import com.pragma.users.infrastructure.constants.InfrastructureProperties;
import com.pragma.users.infrastructure.constants.SecurityConstants;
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

import java.nio.charset.StandardCharsets;

@Component
@Order(BootstrapConstants.ADMIN_INITIALIZER_ORDER)
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = InfrastructureProperties.ADMIN_ENABLED_KEY,
        havingValue = InfrastructureProperties.ENABLED_VALUE
)
public class AdminInitializer implements CommandLineRunner {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value(InfrastructureProperties.ADMIN_EMAIL)
    private String email;

    @Value(InfrastructureProperties.ADMIN_PASSWORD)
    private String password;

    @Override
    @Transactional
    public void run(String... args) {

        if (email.isBlank()) {
            throw new IllegalStateException(
                    InfrastructureErrorMessages.ADMIN_EMAIL_REQUIRED
            );
        }

        var existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {

            if (!SecurityConstants.ADMIN_ROLE.equals(
                    existingUser.get().getRole().getName()
            )) {
                throw new IllegalStateException(
                        InfrastructureErrorMessages.ADMIN_EMAIL_BELONGS_TO_ANOTHER_ROLE
                );
            }

            return;
        }

        if (password.isBlank()
                || password.length() < BootstrapConstants.MIN_ADMIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > ValidationConstants.BCRYPT_MAX_PASSWORD_BYTES) {

            throw new IllegalStateException(
                    InfrastructureErrorMessages.INVALID_ADMIN_PASSWORD_LENGTH
            );
        }

        RoleEntity role = roleRepository.findByName(SecurityConstants.ADMIN_ROLE)
                .orElseThrow(() ->
                        new IllegalStateException(InfrastructureErrorMessages.ADMIN_ROLE_NOT_FOUND)
                );

        UserEntity admin = new UserEntity();

        admin.setName(BootstrapConstants.ADMIN_NAME);
        admin.setLastName(BootstrapConstants.ADMIN_LAST_NAME);
        admin.setDocumentNumber(BootstrapConstants.ADMIN_DOCUMENT_NUMBER);
        admin.setPhoneNumber(BootstrapConstants.ADMIN_PHONE_NUMBER);
        admin.setBirthDate(BootstrapConstants.ADMIN_BIRTH_DATE);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(role);

        userRepository.save(admin);
    }
}
