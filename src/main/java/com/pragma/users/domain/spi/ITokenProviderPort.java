package com.pragma.users.domain.spi;

public interface ITokenProviderPort {
    String generateToken(Long userId, String role);
}

