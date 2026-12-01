package com.pragma.users.application.dto.response;

public record UserEmailResponseDto(
        Long userId,
        String email
) {
}