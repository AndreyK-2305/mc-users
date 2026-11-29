package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.EmployeeActivationRequestDto;
import com.pragma.users.application.dto.request.EmployeeRequestDto;
import com.pragma.users.application.dto.response.EmployeeResponseDto;
import com.pragma.users.application.handler.impl.EmployeeHandler;
import com.pragma.users.domain.model.EmployeeCreationResult;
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
@RequestMapping("/internal/employees")
@RequiredArgsConstructor
@Tag(name = "Internal employee operations")
public class EmployeeRestController {

    private static final String UUID_PATTERN = "[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";

    private final EmployeeHandler employeeHandler;

    @PostMapping
    @Operation(summary = "Create a disabled employee or recover an existing operation", responses = {
            @ApiResponse(responseCode = "201", description = "Employee created and disabled"),
            @ApiResponse(responseCode = "200", description = "Matching operation already created the employee"),
            @ApiResponse(responseCode = "400", description = "Invalid header, body, or EMPLOYEE role ID", content = @Content),
            @ApiResponse(responseCode = "401", description = "Bearer token is missing or invalid", content = @Content),
            @ApiResponse(responseCode = "403", description = "OWNER role and service credential are required", content = @Content),
            @ApiResponse(responseCode = "409", description = "The email or operation key conflicts with an existing request", content = @Content)
    })
    public ResponseEntity<EmployeeResponseDto> createEmployee(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(schema = @Schema(type = "string", format = "uuid"))
            @RequestHeader("Idempotency-Key") @Pattern(regexp = UUID_PATTERN) String operationId,
            @Valid @RequestBody EmployeeRequestDto request
    ) {
        EmployeeCreationResult result = employeeHandler.createEmployee(
                UUID.fromString(operationId), Long.parseLong(jwt.getSubject()), request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(new EmployeeResponseDto(result.employeeId()));
    }

    @PostMapping("/{employeeId}/activate")
    @Operation(summary = "Enable the employee after restaurant association", responses = {
            @ApiResponse(responseCode = "204", description = "Employee enabled or already enabled by this operation"),
            @ApiResponse(responseCode = "400", description = "Invalid header, employee ID, or restaurant ID", content = @Content),
            @ApiResponse(responseCode = "401", description = "Bearer token is missing or invalid", content = @Content),
            @ApiResponse(responseCode = "403", description = "OWNER role and service credential are required", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee operation not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Employee, owner, or restaurant does not match the operation", content = @Content)
    })
    public ResponseEntity<Void> activateEmployee(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(schema = @Schema(type = "string", format = "uuid"))
            @RequestHeader("Idempotency-Key") @Pattern(regexp = UUID_PATTERN) String operationId,
            @PathVariable("employeeId") @Positive long employeeId,
            @Valid @RequestBody EmployeeActivationRequestDto request
    ) {
        employeeHandler.activateEmployee(UUID.fromString(operationId), Long.parseLong(jwt.getSubject()),
                request.restaurantId(), employeeId);
        return ResponseEntity.noContent().build();
    }
}
