package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.OwnerRequestDto;
import com.pragma.users.application.dto.request.CustomerRequestDto;
import com.pragma.users.application.dto.response.CustomerContactResponseDto;
import com.pragma.users.application.dto.response.UserRoleResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.application.mapper.IOwnerRequestMapper;
import com.pragma.users.application.mapper.ICustomerRequestMapper;
import com.pragma.users.application.dto.response.UserEmailResponseDto;
import com.pragma.users.domain.api.IUserServicePort;
import com.pragma.users.domain.model.User;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserHandler implements IUserHandler {

    private final IUserServicePort userServicePort;
    private final IOwnerRequestMapper ownerRequestMapper;
    private final ICustomerRequestMapper customerRequestMapper;

    @Override
    public void createOwner(OwnerRequestDto ownerRequestDto) {
        User user = ownerRequestMapper.toUser(ownerRequestDto);
        userServicePort.createOwner(user);
    }

    @Override
    public void createCustomer(CustomerRequestDto customerRequestDto) {
        User user = customerRequestMapper.toUser(customerRequestDto);
        userServicePort.createCustomer(user, customerRequestDto.getRoleId());
    }

    @Override
    public UserRoleResponseDto getUserRole(Long userId) {
        return new UserRoleResponseDto(userServicePort.getUserRole(userId));
    }

    @Override
    public CustomerContactResponseDto getCustomerContact(Long customerId) {

        String phoneNumber = userServicePort
                .getCustomerPhoneNumber(customerId);

        return new CustomerContactResponseDto(
                customerId,
                phoneNumber
        );
    }

    @Override
    public UserEmailResponseDto getCustomerEmail(Long customerId) {

        return new UserEmailResponseDto(
                customerId,
                userServicePort.getCustomerEmail(customerId)
        );
    }

    @Override
    public UserEmailResponseDto getEmployeeEmail(Long employeeId) {

        return new UserEmailResponseDto(
                employeeId,
                userServicePort.getEmployeeEmail(employeeId)
        );
    }
}
