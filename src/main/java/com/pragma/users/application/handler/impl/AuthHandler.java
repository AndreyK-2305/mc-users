package com.pragma.users.application.handler.impl;

import com.pragma.users.application.constants.AuthConstants;
import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;
import com.pragma.users.application.handler.IAuthHandler;
import com.pragma.users.domain.api.IAuthServicePort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthHandler implements IAuthHandler {

    private final IAuthServicePort authServicePort;

    @Override
    public LoginResponseDto login(LoginRequestDto request) {

        String token = authServicePort.login(
                request.getEmail(),
                request.getPassword()
        );

        return new LoginResponseDto(token, AuthConstants.BEARER_TOKEN_TYPE);
    }
}
