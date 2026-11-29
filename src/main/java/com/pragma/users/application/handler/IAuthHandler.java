package com.pragma.users.application.handler;

import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;

public interface IAuthHandler {

    LoginResponseDto login(LoginRequestDto request);
}