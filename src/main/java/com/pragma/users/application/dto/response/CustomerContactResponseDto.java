package com.pragma.users.application.dto.response;

public record CustomerContactResponseDto(
        Long customerId,
        String phoneNumber
) {
}