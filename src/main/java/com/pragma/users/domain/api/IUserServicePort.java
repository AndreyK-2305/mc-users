package com.pragma.users.domain.api;

import com.pragma.users.domain.model.User;

public interface IUserServicePort{
    void createOwner(User user);

    String getUserRole(Long userId);
}
