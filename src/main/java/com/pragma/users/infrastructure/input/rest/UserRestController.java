package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.constants.DomainErrorMessages;
import com.pragma.users.infrastructure.constants.EndpointPaths;
import com.pragma.users.infrastructure.constants.HttpConstants;
import com.pragma.users.infrastructure.constants.OpenApiConstants;
import com.pragma.users.infrastructure.constants.OpenApiDescriptions;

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
@RequestMapping(EndpointPaths.USERS)
@RequiredArgsConstructor
@Tag(
        name = OpenApiDescriptions.USERS_TAG,
        description = OpenApiDescriptions.USERS_TAG_DESCRIPTION
)
public class UserRestController {

    private final IUserHandler userHandler;

    @SecurityRequirement(name = OpenApiConstants.BEARER_AUTH_SCHEME)
    @Operation(
            summary = OpenApiDescriptions.CREATE_OWNER_SUMMARY,
            description = OpenApiDescriptions.CREATE_OWNER_DESCRIPTION
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = OpenApiConstants.CREATED,
                    description = OpenApiDescriptions.OWNER_CREATED,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.BAD_REQUEST,
                    description = OpenApiDescriptions.INVALID_OWNER_REQUEST
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.UNAUTHORIZED,
                    description = OpenApiDescriptions.INVALID_BEARER_TOKEN,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.FORBIDDEN,
                    description = OpenApiDescriptions.ADMIN_ROLE_REQUIRED,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.CONFLICT,
                    description = OpenApiDescriptions.EMAIL_ALREADY_EXISTS
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.INTERNAL_SERVER_ERROR,
                    description = OpenApiDescriptions.INTERNAL_SERVER_ERROR
            )
    })
    @PostMapping(EndpointPaths.OWNERS)
    public ResponseEntity<Void> createOwner(
            @Valid @RequestBody OwnerRequestDto ownerRequestDto
    ) {
        userHandler.createOwner(ownerRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping(EndpointPaths.CUSTOMERS)
    @SecurityRequirements
    @Operation(summary = OpenApiDescriptions.CREATE_CUSTOMER_SUMMARY, description = OpenApiDescriptions.CREATE_CUSTOMER_DESCRIPTION)
    @ApiResponses({
            @ApiResponse(responseCode = OpenApiConstants.CREATED, description = OpenApiDescriptions.CUSTOMER_CREATED, content = @Content),
            @ApiResponse(responseCode = OpenApiConstants.BAD_REQUEST, description = OpenApiDescriptions.INVALID_CUSTOMER_REQUEST),
            @ApiResponse(responseCode = OpenApiConstants.CONFLICT, description = OpenApiDescriptions.EMAIL_ALREADY_EXISTS)
    })
    public ResponseEntity<Void> createCustomer(
            @Valid @RequestBody CustomerRequestDto customerRequestDto
    ) {
        userHandler.createCustomer(customerRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @SecurityRequirement(name = OpenApiConstants.BEARER_AUTH_SCHEME)
    @Operation(summary = OpenApiDescriptions.USER_ROLE_SUMMARY)
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = OpenApiConstants.OK,
                    description = OpenApiDescriptions.USER_ROLE_RETRIEVED,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserRoleResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.BAD_REQUEST,
                    description = OpenApiDescriptions.INVALID_USER_IDENTIFIER_FORMAT,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.UNAUTHORIZED,
                    description = OpenApiDescriptions.INVALID_BEARER_TOKEN,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.FORBIDDEN,
                    description = OpenApiDescriptions.ADMIN_ROLE_REQUIRED,
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = OpenApiConstants.NOT_FOUND,
                    description = DomainErrorMessages.USER_NOT_FOUND,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(type = OpenApiConstants.OBJECT_TYPE, requiredProperties = HttpConstants.MESSAGE_FIELD),
                            schemaProperties = @SchemaProperty(
                                    name = HttpConstants.MESSAGE_FIELD,
                                    schema = @Schema(type = OpenApiConstants.STRING_TYPE, example = DomainErrorMessages.USER_NOT_FOUND)
                            )
                    )
            )
    })
    @GetMapping(EndpointPaths.USER_ROLE)
    public ResponseEntity<UserRoleResponseDto> getUserRole(
            @PathVariable(HttpConstants.USER_ID_PATH_VARIABLE) Long userId
    ) {
        return ResponseEntity.ok(userHandler.getUserRole(userId));
    }
}
