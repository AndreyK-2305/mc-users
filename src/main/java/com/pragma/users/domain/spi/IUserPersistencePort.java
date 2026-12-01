package com.pragma.users.domain.spi;

import com.pragma.users.domain.model.User;

import java.util.Optional;

public interface IUserPersistencePort {
    void saveUser(User user);
    boolean verifyUserByEmail(String email);
    Optional<String> findRoleNameByUserId(Long userId);
    Optional<User> findByEmail(String email);
    Optional<String> findEnabledPhoneNumberByUserIdAndRoleName(
            Long userId,
            String roleName
    );
    Optional<String> findEmailByUserIdAndRoleName(
            Long userId,
            String roleName
    );
}
