package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.constants.UserConstants;
import com.pragma.users.infrastructure.constants.BootstrapConstants;
import com.pragma.users.infrastructure.constants.SecurityConstants;
import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(BootstrapConstants.ROLE_INITIALIZER_ORDER)
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final IRoleRepository roleRepository;

    @Override
    public void run(String... args) {

        createRoleIfNotExists(SecurityConstants.ADMIN_ROLE, BootstrapConstants.ADMIN_ROLE_DESCRIPTION);
        createRoleIfNotExists(UserConstants.OWNER_ROLE, BootstrapConstants.OWNER_ROLE_DESCRIPTION);
        createRoleIfNotExists(UserConstants.EMPLOYEE_ROLE, BootstrapConstants.EMPLOYEE_ROLE_DESCRIPTION);
        createRoleIfNotExists(UserConstants.CUSTOMER_ROLE, BootstrapConstants.CUSTOMER_ROLE_DESCRIPTION);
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
