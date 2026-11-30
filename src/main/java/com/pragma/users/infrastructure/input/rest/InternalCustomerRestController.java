package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.response.CustomerContactResponseDto;
import com.pragma.users.application.handler.IUserHandler;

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
@RequestMapping("/internal/customers")
@RequiredArgsConstructor
@Tag(
        name = "Internal Customers",
        description = "Internal customer information operations"
)
@SecurityScheme(
        name = "customerContactToken",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = "X-Service-Token"
)
@SecurityRequirement(name = "customerContactToken")
public class InternalCustomerRestController {

    private final IUserHandler userHandler;

    @GetMapping("/{customerId}/contact")
    @Operation(
            summary = "Retrieve customer contact information",
            description = """
                    Internal endpoint for service-to-service
                    communication. Returns the registered phone
                    number of an enabled CUSTOMER account.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Customer contact retrieved"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid customer ID"
    )
    @ApiResponse(
            responseCode = "401",
            description = "Missing or invalid service credential"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Enabled customer not found"
    )
    public ResponseEntity<CustomerContactResponseDto> getCustomerContact(

            @Parameter(
                    description = "Customer ID",
                    schema = @Schema(
                            type = "integer",
                            format = "int64",
                            minimum = "1"
                    )
            )
            @PathVariable("customerId") Long customerId
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(userHandler.getCustomerContact(customerId));
    }
}