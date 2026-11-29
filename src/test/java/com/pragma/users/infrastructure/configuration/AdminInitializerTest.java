package com.pragma.users.infrastructure.configuration;

import com.pragma.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.users.infrastructure.out.jpa.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AdminInitializerTest {

    private static final String EMAIL = "admin@example.test";

    private final IUserRepository userRepository = mock(IUserRepository.class);
    private final IRoleRepository roleRepository = mock(IRoleRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(AdminInitializer.class)
            .withBean(IUserRepository.class, () -> userRepository)
            .withBean(IRoleRepository.class, () -> roleRepository)
            .withBean(PasswordEncoder.class, () -> passwordEncoder);

    @Test
    void shouldNotRegisterInitializerWhenBootstrapIsDisabled() {
        contextRunner.withPropertyValues("bootstrap.admin.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(AdminInitializer.class));

        verifyNoInteractions(userRepository, roleRepository, passwordEncoder);
    }

    @Test
    void shouldRejectConfiguredEmailThatBelongsToAnotherRole() {
        UserEntity owner = new UserEntity();
        owner.setRole(new RoleEntity(1L, "OWNER", "Restaurant owner"));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(owner));

        contextRunner.withPropertyValues(
                        "bootstrap.admin.enabled=true",
                        "bootstrap.admin.email=" + EMAIL,
                        "bootstrap.admin.password="
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(AdminInitializer.class);
                    AdminInitializer initializer = context.getBean(AdminInitializer.class);

                    IllegalStateException error = assertThrows(IllegalStateException.class, initializer::run);

                    assertEquals("Administrator email belongs to another role", error.getMessage());
                });

        verify(userRepository).findByEmail(EMAIL);
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(roleRepository, passwordEncoder);
    }
}
