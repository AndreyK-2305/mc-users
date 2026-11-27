package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.handler.IUserHandler;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserRestController {

    private final IUserHandler userHandler;

    @PostMapping("/owners")
    public ResponseEntity<Void> createOwner(
            @Valid @RequestBody OwnerRequestDto ownerRequestDto
    ) {
        userHandler.createOwner(ownerRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}