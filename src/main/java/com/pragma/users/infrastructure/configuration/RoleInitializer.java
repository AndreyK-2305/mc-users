package com.pragma.users.infrastructure.configuration;

import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final IRoleRepository roleRepository;

    @Override
    public void run(String... args) {

        createRoleIfNotExists("ADMIN", "System administrator");
        createRoleIfNotExists("OWNER", "Restaurant owner");
        createRoleIfNotExists("EMPLOYEE", "Restaurant employee");
        createRoleIfNotExists("CUSTOMER", "Restaurant customer");
    }

    private void createRoleIfNotExists(
            String name,
            String description
    ) {
        if (roleRepository.findByName(name).isEmpty()) {

            RoleEntity role = new RoleEntity(
                    null,
                    name,
                    description
            );

            roleRepository.save(role);
        }
    }
}