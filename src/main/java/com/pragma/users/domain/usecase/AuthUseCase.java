package com.pragma.users.domain.usecase;

import com.pragma.users.domain.api.IAuthServicePort;
import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.domain.spi.IUserPersistencePort;

import java.util.Optional;

public class AuthUseCase implements IAuthServicePort {
    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncodePort passwordEncodePort;
    private final ITokenProviderPort tokenProviderPort;


    public AuthUseCase(
            IUserPersistencePort userPersistencePort,
            IPasswordEncodePort passwordEncodePort,
            ITokenProviderPort tokenProviderPort
    ) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncodePort = passwordEncodePort;
        this.tokenProviderPort = tokenProviderPort;
    }


    @Override
    public String login(String email, String password) {

        User user = userPersistencePort.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncodePort.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return tokenProviderPort.generateToken(
                user.getId(),
                user.getRole().getName()
        );
    }
}
