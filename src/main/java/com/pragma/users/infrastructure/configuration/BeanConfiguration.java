package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.api.IAuthServicePort;
import com.pragma.users.domain.api.IEmployeeServicePort;
import com.pragma.users.domain.api.IUserServicePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.IEmployeePersistencePort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.usecase.AuthUseCase;
import com.pragma.users.domain.usecase.EmployeeUseCase;
import com.pragma.users.domain.usecase.UserUseCase;

import com.pragma.users.infrastructure.out.jpa.adapter.RoleJpaAdapter;
import com.pragma.users.infrastructure.out.jpa.adapter.UserJpaAdapter;
import com.pragma.users.infrastructure.out.jpa.mapper.IRoleEntityMapper;
import com.pragma.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.users.infrastructure.out.jpa.repository.IRoleRepository;
import com.pragma.users.infrastructure.out.jpa.repository.IUserRepository;
import com.pragma.users.infrastructure.out.security.adapter.BCryptPasswordAdapter;
import com.pragma.users.infrastructure.out.security.adapter.JwtTokenAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

@Configuration
public class BeanConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public IPasswordEncodePort passwordEncodePort(
            PasswordEncoder passwordEncoder
    ) {
        return new BCryptPasswordAdapter(passwordEncoder);
    }

    @Bean
    public IUserPersistencePort userPersistencePort(
            IUserRepository userRepository,
            IUserEntityMapper userEntityMapper
    ) {
        return new UserJpaAdapter(
                userRepository,
                userEntityMapper
        );
    }

    @Bean
    public IRolePersistencePort rolePersistencePort(
            IRoleRepository roleRepository,
            IRoleEntityMapper roleEntityMapper
    ) {
        return new RoleJpaAdapter(
                roleRepository,
                roleEntityMapper
        );
    }

    @Bean
    public IUserServicePort userServicePort(
            IUserPersistencePort userPersistencePort,
            IPasswordEncodePort passwordEncodePort,
            IRolePersistencePort rolePersistencePort
    ) {
        return new UserUseCase(
                userPersistencePort,
                passwordEncodePort,
                rolePersistencePort
        );
    }

    @Bean
    public ITokenProviderPort tokenProviderPort(JwtEncoder jwtEncoder) {
        return new JwtTokenAdapter(jwtEncoder);
    }

    @Bean
    public IAuthServicePort authServicePort(
            IUserPersistencePort userPersistencePort,
            IPasswordEncodePort passwordEncodePort,
            ITokenProviderPort tokenProviderPort
    ) {
        return new AuthUseCase(
                userPersistencePort,
                passwordEncodePort,
                tokenProviderPort
        );
    }

    @Bean
    public IEmployeeServicePort employeeServicePort(IEmployeePersistencePort employeePersistencePort,
            IUserPersistencePort userPersistencePort, IRolePersistencePort rolePersistencePort,
            IPasswordEncodePort passwordEncodePort) {
        return new EmployeeUseCase(employeePersistencePort, userPersistencePort, rolePersistencePort, passwordEncodePort);
    }
}
