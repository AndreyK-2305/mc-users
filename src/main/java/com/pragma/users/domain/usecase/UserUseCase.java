package com.pragma.users.domain.usecase;

import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.domain.api.IUserServicePort;

public class UserUseCase implements IUserServicePort {

    private final  IUserPersistencePort userPersistencePort;
    private final IRolePersistencePort rolePersistencePort;
    private final  IPasswordEncodePort passwordEncodePort;

    private static final String OWNER_ROLE = "OWNER";   //Constant to reference Owner Role may change

    public UserUseCase(
            IUserPersistencePort userPersistencePort,
            IPasswordEncodePort passwordEncodePort,
            IRolePersistencePort rolePersistencePort
    ) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncodePort = passwordEncodePort;
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public void createOwner(User user) {
        if(!user.isAdult()){
            throw new UnderAgeUserException();
        }
        if(userPersistencePort.verifyUserByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException();
        }

        Role role = rolePersistencePort.findRoleByName(OWNER_ROLE)
                .orElseThrow(RoleNotFoundException::new);

        user.setRole(role);
        user.setPassword(passwordEncodePort.encode(user.getPassword()));
        userPersistencePort.saveUser(user);
    }

    @Override
    public String getUserRole(Long userId) {
        return userPersistencePort.findRoleNameByUserId(userId)
                .orElseThrow(UserNotFoundException::new);
    }
}
