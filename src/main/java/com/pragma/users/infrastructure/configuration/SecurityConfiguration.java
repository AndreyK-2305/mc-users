package com.pragma.users.infrastructure.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;


@Configuration
@EnableWebSecurity
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class SecurityConfiguration {

    @Bean
    @Order(3)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            @Value("${internal.service-token:}") String serviceToken
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST, "/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST, "/users/customers"
                        ).permitAll()

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST, "/users/owners"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET, "/users/*/role"
                        ).hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/internal/employees", "/internal/employees/*/activate")
                        .access(new InternalEmployeeAuthorization(serviceToken)::authorize)

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth ->
                        oauth.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain customerContactSecurityFilterChain(
            HttpSecurity http,
            @Value("${internal.customer-contact-token:}")
            String customerContactToken
    ) throws Exception {

        InternalCustomerContactAuthorization authorization =
                new InternalCustomerContactAuthorization(
                        customerContactToken
                );

        http
                .securityMatcher("/internal/customers/*/contact")

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .requestCache(AbstractHttpConfigurer::disable)

                .exceptionHandling(exceptions ->
                        exceptions.authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.GET,
                                "/internal/customers/*/contact"
                        )
                        .access(authorization::authorize)

                        .anyRequest().denyAll()
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain userEmailSecurityFilterChain(
            HttpSecurity http,
            @Value("${internal.user-email-token:}")
            String userEmailToken
    ) throws Exception {

        InternalCustomerContactAuthorization authorization =
                new InternalCustomerContactAuthorization(
                        userEmailToken
                );

        String[] emailPaths = {
                "/internal/customers/*/email",
                "/internal/employees/*/email"
        };

        http
                .securityMatcher(emailPaths)

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .requestCache(AbstractHttpConfigurer::disable)

                .exceptionHandling(exceptions ->
                        exceptions.authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.GET,
                                emailPaths
                        )
                        .access(authorization::authorize)

                        .anyRequest().denyAll()
                );

        return http.build();
    }
}
