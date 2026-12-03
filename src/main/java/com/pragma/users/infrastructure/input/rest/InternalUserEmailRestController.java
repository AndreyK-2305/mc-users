package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.response.UserEmailResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.constants.DomainErrorMessages;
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
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(EndpointPaths.INTERNAL)
@RequiredArgsConstructor
@Tag(
        name = OpenApiDescriptions.USER_EMAIL_TAG,
        description = OpenApiDescriptions.USER_EMAIL_TAG_DESCRIPTION
)
@SecurityScheme(
        name = OpenApiConstants.USER_EMAIL_TOKEN_SCHEME,
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = HttpConstants.SERVICE_TOKEN_HEADER
)
@SecurityRequirement(name = OpenApiConstants.USER_EMAIL_TOKEN_SCHEME)
@ApiResponse(responseCode = OpenApiConstants.OK, description = OpenApiDescriptions.EMAIL_RETRIEVED)
@ApiResponse(responseCode = OpenApiConstants.BAD_REQUEST, description = OpenApiDescriptions.INVALID_USER_ID)
@ApiResponse(responseCode = OpenApiConstants.UNAUTHORIZED, description = OpenApiDescriptions.INVALID_SERVICE_CREDENTIAL)
@ApiResponse(responseCode = OpenApiConstants.NOT_FOUND, description = DomainErrorMessages.USER_NOT_FOUND)
public class InternalUserEmailRestController {

    private final IUserHandler userHandler;

    @GetMapping(EndpointPaths.CUSTOMER_EMAIL)
    @Operation(summary = OpenApiDescriptions.CUSTOMER_EMAIL_SUMMARY)
    public ResponseEntity<UserEmailResponseDto> getCustomerEmail(
            @PathVariable(HttpConstants.CUSTOMER_ID_PATH_VARIABLE) Long customerId
    ) {

        return emailResponse(
                userHandler.getCustomerEmail(customerId)
        );
    }

    @GetMapping(EndpointPaths.EMPLOYEE_EMAIL)
    @Operation(summary = OpenApiDescriptions.EMPLOYEE_EMAIL_SUMMARY)
    public ResponseEntity<UserEmailResponseDto> getEmployeeEmail(
            @PathVariable(HttpConstants.EMPLOYEE_ID_PATH_VARIABLE) Long employeeId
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
