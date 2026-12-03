package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.EmployeeActivationRequestDto;
import com.pragma.users.application.dto.request.EmployeeRequestDto;
import com.pragma.users.application.dto.response.EmployeeResponseDto;
import com.pragma.users.application.handler.impl.EmployeeHandler;
import com.pragma.users.domain.constants.DomainErrorMessages;
import com.pragma.users.domain.model.EmployeeCreationResult;
import com.pragma.users.infrastructure.constants.EndpointPaths;
import com.pragma.users.infrastructure.constants.HttpConstants;
import com.pragma.users.infrastructure.constants.OpenApiConstants;
import com.pragma.users.infrastructure.constants.OpenApiDescriptions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(EndpointPaths.INTERNAL_EMPLOYEES)
@RequiredArgsConstructor
@Tag(name = OpenApiDescriptions.EMPLOYEE_OPERATIONS_TAG)
public class EmployeeRestController {

    private final EmployeeHandler employeeHandler;

    @PostMapping
    @Operation(summary = OpenApiDescriptions.CREATE_EMPLOYEE_SUMMARY, responses = {
            @ApiResponse(responseCode = OpenApiConstants.CREATED, description = OpenApiDescriptions.EMPLOYEE_CREATED),
            @ApiResponse(responseCode = OpenApiConstants.OK, description = OpenApiDescriptions.EMPLOYEE_ALREADY_CREATED),
            @ApiResponse(
                    responseCode = OpenApiConstants.BAD_REQUEST,
                    description = OpenApiDescriptions.INVALID_EMPLOYEE_REQUEST,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.UNAUTHORIZED,
                    description = OpenApiDescriptions.INVALID_BEARER_TOKEN,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.FORBIDDEN,
                    description = OpenApiDescriptions.EMPLOYEE_AUTHORIZATION_REQUIRED,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.CONFLICT,
                    description = OpenApiDescriptions.EMPLOYEE_CREATION_CONFLICT,
                    content = @Content
            )
    })
    public ResponseEntity<EmployeeResponseDto> createEmployee(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(schema = @Schema(type = OpenApiConstants.STRING_TYPE, format = OpenApiConstants.UUID_FORMAT))
            @RequestHeader(HttpConstants.IDEMPOTENCY_KEY_HEADER)
            @Pattern(regexp = HttpConstants.UUID_PATTERN) String operationId,
            @Valid @RequestBody EmployeeRequestDto request
    ) {
        EmployeeCreationResult result = employeeHandler.createEmployee(
                UUID.fromString(operationId), Long.parseLong(jwt.getSubject()), request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(new EmployeeResponseDto(result.employeeId()));
    }

    @PostMapping(EndpointPaths.ACTIVATE_EMPLOYEE)
    @Operation(summary = OpenApiDescriptions.ACTIVATE_EMPLOYEE_SUMMARY, responses = {
            @ApiResponse(responseCode = OpenApiConstants.NO_CONTENT, description = OpenApiDescriptions.EMPLOYEE_ENABLED),
            @ApiResponse(
                    responseCode = OpenApiConstants.BAD_REQUEST,
                    description = OpenApiDescriptions.INVALID_ACTIVATION_REQUEST,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.UNAUTHORIZED,
                    description = OpenApiDescriptions.INVALID_BEARER_TOKEN,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.FORBIDDEN,
                    description = OpenApiDescriptions.EMPLOYEE_AUTHORIZATION_REQUIRED,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.NOT_FOUND,
                    description = DomainErrorMessages.EMPLOYEE_OPERATION_NOT_FOUND,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.CONFLICT,
                    description = OpenApiDescriptions.EMPLOYEE_ACTIVATION_CONFLICT,
                    content = @Content
            )
    })
    public ResponseEntity<Void> activateEmployee(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(schema = @Schema(type = OpenApiConstants.STRING_TYPE, format = OpenApiConstants.UUID_FORMAT))
            @RequestHeader(HttpConstants.IDEMPOTENCY_KEY_HEADER)
            @Pattern(regexp = HttpConstants.UUID_PATTERN) String operationId,
            @PathVariable(HttpConstants.EMPLOYEE_ID_PATH_VARIABLE) @Positive long employeeId,
            @Valid @RequestBody EmployeeActivationRequestDto request
    ) {
        employeeHandler.activateEmployee(UUID.fromString(operationId), Long.parseLong(jwt.getSubject()),
                request.restaurantId(), employeeId);
        return ResponseEntity.noContent().build();
    }
}
