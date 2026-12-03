package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.constants.RequestSchemaConstants;
import com.pragma.users.application.dto.response.CustomerContactResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.infrastructure.constants.EndpointPaths;
import com.pragma.users.infrastructure.constants.HttpConstants;
import com.pragma.users.infrastructure.constants.OpenApiConstants;
import com.pragma.users.infrastructure.constants.OpenApiDescriptions;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(EndpointPaths.INTERNAL_CUSTOMERS)
@RequiredArgsConstructor
@Tag(
        name = OpenApiDescriptions.CUSTOMER_CONTACT_TAG,
        description = OpenApiDescriptions.CUSTOMER_CONTACT_TAG_DESCRIPTION
)
@SecurityScheme(
        name = OpenApiConstants.CUSTOMER_CONTACT_TOKEN_SCHEME,
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = HttpConstants.SERVICE_TOKEN_HEADER
)
@SecurityRequirement(name = OpenApiConstants.CUSTOMER_CONTACT_TOKEN_SCHEME)
public class InternalCustomerRestController {

    private final IUserHandler userHandler;

    @GetMapping(EndpointPaths.CUSTOMER_CONTACT)
    @Operation(
            summary = OpenApiDescriptions.CUSTOMER_CONTACT_SUMMARY,
            description = OpenApiDescriptions.CUSTOMER_CONTACT_DESCRIPTION
    )
    @ApiResponse(
            responseCode = OpenApiConstants.OK,
            description = OpenApiDescriptions.CUSTOMER_CONTACT_RETRIEVED
    )
    @ApiResponse(
            responseCode = OpenApiConstants.BAD_REQUEST,
            description = OpenApiDescriptions.INVALID_CUSTOMER_ID
    )
    @ApiResponse(
            responseCode = OpenApiConstants.UNAUTHORIZED,
            description = OpenApiDescriptions.MISSING_OR_INVALID_SERVICE_CREDENTIAL
    )
    @ApiResponse(
            responseCode = OpenApiConstants.NOT_FOUND,
            description = OpenApiDescriptions.ENABLED_CUSTOMER_NOT_FOUND
    )
    public ResponseEntity<CustomerContactResponseDto> getCustomerContact(

            @Parameter(
                    description = OpenApiDescriptions.CUSTOMER_ID,
                    schema = @Schema(
                            type = RequestSchemaConstants.INTEGER_TYPE,
                            format = RequestSchemaConstants.INT64_FORMAT,
                            minimum = RequestSchemaConstants.POSITIVE_ID_MINIMUM
                    )
            )
            @PathVariable(HttpConstants.CUSTOMER_ID_PATH_VARIABLE) Long customerId
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(userHandler.getCustomerContact(customerId));
    }
}
