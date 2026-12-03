package com.pragma.users.infrastructure.configuration;

import com.pragma.users.infrastructure.constants.EndpointPaths;
import com.pragma.users.infrastructure.constants.InfrastructureProperties;
import com.pragma.users.infrastructure.constants.JwtConstants;
import com.pragma.users.infrastructure.constants.OpenApiConstants;
import com.pragma.users.infrastructure.constants.SecurityConstants;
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
        name = OpenApiConstants.BEARER_AUTH_SCHEME,
        type = SecuritySchemeType.HTTP,
        scheme = OpenApiConstants.BEARER_SCHEME,
        bearerFormat = JwtConstants.TYPE
)
public class SecurityConfiguration {

    @Bean
    @Order(SecurityConstants.DEFAULT_FILTER_ORDER)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            @Value(InfrastructureProperties.EMPLOYEE_SERVICE_TOKEN) String serviceToken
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
                                HttpMethod.POST, EndpointPaths.AUTH_LOGIN
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST, EndpointPaths.CREATE_CUSTOMER
                        ).permitAll()

                        .requestMatchers(
                                EndpointPaths.SWAGGER_UI_ASSETS,
                                EndpointPaths.SWAGGER_UI_PAGE,
                                EndpointPaths.API_DOCS
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST, EndpointPaths.CREATE_OWNER
                        ).hasRole(SecurityConstants.ADMIN_ROLE)

                        .requestMatchers(
                                HttpMethod.GET, EndpointPaths.USER_ROLE_MATCHER
                        ).hasRole(SecurityConstants.ADMIN_ROLE)

                        .requestMatchers(
                                HttpMethod.POST,
                                EndpointPaths.INTERNAL_EMPLOYEES,
                                EndpointPaths.ACTIVATE_EMPLOYEE_MATCHER
                        )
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

        authoritiesConverter.setAuthoritiesClaimName(JwtConstants.ROLE_CLAIM);
        authoritiesConverter.setAuthorityPrefix(SecurityConstants.ROLE_AUTHORITY_PREFIX);

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    @Bean
    @Order(SecurityConstants.CUSTOMER_CONTACT_FILTER_ORDER)
    public SecurityFilterChain customerContactSecurityFilterChain(
            HttpSecurity http,
            @Value(InfrastructureProperties.CUSTOMER_CONTACT_TOKEN)
            String customerContactToken
    ) throws Exception {

        InternalCustomerContactAuthorization authorization =
                new InternalCustomerContactAuthorization(
                        customerContactToken
                );

        http
                .securityMatcher(EndpointPaths.CUSTOMER_CONTACT_MATCHER)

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
                                EndpointPaths.CUSTOMER_CONTACT_MATCHER
                        )
                        .access(authorization::authorize)

                        .anyRequest().denyAll()
                );

        return http.build();
    }

    @Bean
    @Order(SecurityConstants.USER_EMAIL_FILTER_ORDER)
    public SecurityFilterChain userEmailSecurityFilterChain(
            HttpSecurity http,
            @Value(InfrastructureProperties.USER_EMAIL_TOKEN)
            String userEmailToken
    ) throws Exception {

        InternalCustomerContactAuthorization authorization =
                new InternalCustomerContactAuthorization(
                        userEmailToken
                );

        String[] emailPaths = {
                EndpointPaths.CUSTOMER_EMAIL_MATCHER,
                EndpointPaths.EMPLOYEE_EMAIL_MATCHER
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
