package com.pragma.users.application.handler;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;

public interface IUserHandler {
    void createOwner(OwnerRequestDto ownerRequestDto);
    void createCustomer(CustomerRequestDto customerRequestDto);
    UserRoleResponseDto getUserRole(Long userId);
}
