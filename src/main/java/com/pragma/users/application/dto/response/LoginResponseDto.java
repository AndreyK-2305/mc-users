package com.pragma.users.application.dto.response;

public record LoginResponseDto(
        String token,
        String tokenType
) {
}