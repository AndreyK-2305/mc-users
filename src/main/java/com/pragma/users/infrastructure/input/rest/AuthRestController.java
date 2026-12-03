package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;
import com.pragma.users.application.handler.IAuthHandler;
import com.pragma.users.domain.constants.DomainErrorMessages;
import com.pragma.users.infrastructure.constants.EndpointPaths;
import com.pragma.users.infrastructure.constants.HttpConstants;
import com.pragma.users.infrastructure.constants.OpenApiConstants;
import com.pragma.users.infrastructure.constants.OpenApiDescriptions;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(EndpointPaths.AUTH)
@RequiredArgsConstructor
@Tag(name = OpenApiDescriptions.AUTH_TAG)
public class AuthRestController {

    private final IAuthHandler authHandler;

    @Operation(summary = OpenApiDescriptions.LOGIN_SUMMARY)
    @ApiResponses({
            @ApiResponse(responseCode = OpenApiConstants.OK,
                    description = OpenApiDescriptions.AUTHENTICATION_SUCCESSFUL),
            @ApiResponse(responseCode = OpenApiConstants.BAD_REQUEST,
                    description = OpenApiDescriptions.INVALID_REQUEST),
            @ApiResponse(
                    responseCode = OpenApiConstants.UNAUTHORIZED,
                    description = DomainErrorMessages.INVALID_CREDENTIALS,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(type = OpenApiConstants.OBJECT_TYPE, requiredProperties = HttpConstants.MESSAGE_FIELD),
                            schemaProperties = @SchemaProperty(
                                    name = HttpConstants.MESSAGE_FIELD,
                                    schema = @Schema(type = OpenApiConstants.STRING_TYPE, example = DomainErrorMessages.INVALID_CREDENTIALS)
                            )
                    )
            )
    })
    @PostMapping(EndpointPaths.LOGIN)
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authHandler.login(request));
    }
}
