package com.pragma.users.infrastructure.documentation;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfiguration {

    private static final String INTERNAL_TOKEN_SCHEME = "internalServiceToken";

    @Bean
    public OpenAPI customOpenApi(@Value("${appdescription}") String appDescription,
                                 @Value("${appversion}") String appVersion){
        return new OpenAPI()
            .components(new Components().addSecuritySchemes(INTERNAL_TOKEN_SCHEME,
                    new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                            .in(SecurityScheme.In.HEADER).name("X-Service-Token")))
            .info(new Info()
                .title("Hexagonal Power-up API")
                .version(appVersion)
                .description(appDescription)
                .termsOfService("http://swagger.io/terms/")
                .license(new License().name("Apache 2.0").url("http://springdoc.org"))
            );
    }

    @Bean
    public OpenApiCustomizer employeeSecurityRequirements() {
        return openApi -> openApi.getPaths().forEach((path, item) -> {
            if (path.equals("/internal/employees") || path.equals("/internal/employees/{employeeId}/activate")) {
                item.getPost().setSecurity(List.of(new SecurityRequirement()
                        .addList("bearerAuth").addList(INTERNAL_TOKEN_SCHEME)));
            }
        });
    }
}
