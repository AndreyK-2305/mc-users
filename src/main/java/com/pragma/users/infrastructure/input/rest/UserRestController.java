package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;
import com.pragma.users.application.handler.IUserHandler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(
        name = "Users",
        description = "User management operations"
)
public class UserRestController {

    private final IUserHandler userHandler;

    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Create a restaurant owner",
            description = "Registers an adult user with the OWNER role"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Owner created successfully",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or underage user"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Bearer token is missing or invalid",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "The authenticated user does not have the ADMIN role",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Email already exists"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error"
            )
    })
    @PostMapping("/owners")
    public ResponseEntity<Void> createOwner(
            @Valid @RequestBody OwnerRequestDto ownerRequestDto
    ) {
        userHandler.createOwner(ownerRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/customers")
    @SecurityRequirements
    @Operation(summary = "Register a customer", description = "Public registration for the CUSTOMER role")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer created successfully", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request or roleId does not identify CUSTOMER"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<Void> createCustomer(
            @Valid @RequestBody CustomerRequestDto customerRequestDto
    ) {
        userHandler.createCustomer(customerRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Retrieve a user's role")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User role retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserRoleResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid user identifier format",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Bearer token is missing or invalid",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "The authenticated user does not have the ADMIN role",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(type = "object", requiredProperties = "message"),
                            schemaProperties = @SchemaProperty(
                                    name = "message",
                                    schema = @Schema(type = "string", example = "User not found")
                            )
                    )
            )
    })
    @GetMapping("/{id}/role")
    public ResponseEntity<UserRoleResponseDto> getUserRole(
            @PathVariable("id") Long userId
    ) {
        return ResponseEntity.ok(userHandler.getUserRole(userId));
    }
}
