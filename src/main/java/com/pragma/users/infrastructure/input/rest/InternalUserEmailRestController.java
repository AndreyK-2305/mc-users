package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.response.UserEmailResponseDto;
import com.pragma.users.application.handler.IUserHandler;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
@Tag(
        name = "Internal User Emails",
        description = "Internal email lookups for order traceability"
)
@SecurityScheme(
        name = "userEmailToken",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = "X-Service-Token"
)
@SecurityRequirement(name = "userEmailToken")
@ApiResponse(responseCode = "200", description = "Email retrieved")
@ApiResponse(responseCode = "400", description = "Invalid user ID")
@ApiResponse(responseCode = "401", description = "Invalid service credential")
@ApiResponse(responseCode = "404", description = "User not found")
public class InternalUserEmailRestController {

    private final IUserHandler userHandler;

    @GetMapping("/customers/{customerId}/email")
    @Operation(summary = "Retrieve customer email")
    public ResponseEntity<UserEmailResponseDto> getCustomerEmail(
            @PathVariable("customerId") Long customerId
    ) {

        return emailResponse(
                userHandler.getCustomerEmail(customerId)
        );
    }

    @GetMapping("/employees/{employeeId}/email")
    @Operation(summary = "Retrieve employee email")
    public ResponseEntity<UserEmailResponseDto> getEmployeeEmail(
            @PathVariable("employeeId") Long employeeId
    ) {

        return emailResponse(
                userHandler.getEmployeeEmail(employeeId)
        );
    }

    private ResponseEntity<UserEmailResponseDto> emailResponse(
            UserEmailResponseDto response
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}