package com.pragma.users.application.handler;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;

public interface IUserHandler {
    void createOwner(OwnerRequestDto ownerRequestDto);
    UserRoleResponseDto getUserRole(Long userId);
}