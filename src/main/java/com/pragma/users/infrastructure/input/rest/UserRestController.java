package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.handler.IUserHandler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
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
}