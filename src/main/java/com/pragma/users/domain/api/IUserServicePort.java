package com.pragma.users.domain.api;

import com.pragma.users.domain.model.User;

public interface IUserServicePort{
    void createOwner(User user);

    void createCustomer(User user, Long roleId);

    String getUserRole(Long userId);

    String getCustomerPhoneNumber(Long customerId);

    String getCustomerEmail(Long customerId);

    String getEmployeeEmail(Long employeeId);
}
