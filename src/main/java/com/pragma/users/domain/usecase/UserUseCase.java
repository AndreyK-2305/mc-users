package com.pragma.users.domain.usecase;

import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.api.IUserServicePort;

public class UserUseCase implements IUserServicePort {

    private final  IUserPersistencePort userPersistencePort;
    private final  IPasswordEncodePort passwordEncodePort;

    public UserUseCase(
            IUserPersistencePort userPersistencePort,
            IPasswordEncodePort passwordEncodePort
    ) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncodePort = passwordEncodePort;
    }

    @Override
    public void createUser(User user) {
        if(!user.isAdult()){
            throw new UnderAgeUserException();
        }
        if (userPersistencePort.verifyUserByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException();
        }

        user.setPassword(passwordEncodePort.encode(user.getPassword()));
        userPersistencePort.saveUser(user);
    }

}
