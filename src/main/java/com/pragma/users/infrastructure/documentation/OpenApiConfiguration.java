package com.pragma.users.infrastructure.documentation;

import com.pragma.users.infrastructure.constants.EndpointPaths;
import com.pragma.users.infrastructure.constants.HttpConstants;
import com.pragma.users.infrastructure.constants.InfrastructureProperties;
import com.pragma.users.infrastructure.constants.OpenApiConstants;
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

    @Bean
    public OpenAPI customOpenApi(@Value(InfrastructureProperties.API_DESCRIPTION) String appDescription,
                                 @Value(InfrastructureProperties.API_VERSION) String appVersion){
        return new OpenAPI()
            .components(new Components().addSecuritySchemes(OpenApiConstants.INTERNAL_TOKEN_SCHEME,
                    new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                            .in(SecurityScheme.In.HEADER).name(HttpConstants.SERVICE_TOKEN_HEADER)))
            .info(new Info()
                .title(OpenApiConstants.TITLE)
                .version(appVersion)
                .description(appDescription)
                .termsOfService(OpenApiConstants.TERMS_OF_SERVICE_URL)
                .license(new License().name(OpenApiConstants.LICENSE_NAME).url(OpenApiConstants.LICENSE_URL))
            );
    }

    @Bean
    public OpenApiCustomizer employeeSecurityRequirements() {
        return openApi -> openApi.getPaths().forEach((path, item) -> {
            if (path.equals(EndpointPaths.INTERNAL_EMPLOYEES) || path.equals(EndpointPaths.INTERNAL_ACTIVATE_EMPLOYEE)) {
                item.getPost().setSecurity(List.of(new SecurityRequirement()
                        .addList(OpenApiConstants.BEARER_AUTH_SCHEME).addList(OpenApiConstants.INTERNAL_TOKEN_SCHEME)));
            }
        });
    }
}
