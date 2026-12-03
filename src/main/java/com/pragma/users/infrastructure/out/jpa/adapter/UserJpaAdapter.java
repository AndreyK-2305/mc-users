package com.pragma.users.infrastructure.out.jpa.adapter;

import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.infrastructure.constants.PersistenceConstants;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.users.infrastructure.out.jpa.repository.IUserRepository;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserJpaAdapter implements IUserPersistencePort {

    private final IUserRepository userRepository;
    private final IUserEntityMapper userEntityMapper;

    @Override
    public void saveUser(User user) {

        UserEntity userEntity = userEntityMapper.toEntity(user);

        try {
            userRepository.save(userEntity);

        } catch (DataIntegrityViolationException exception) {

            if (exception.getMostSpecificCause() instanceof SQLException sqlException
                    && sqlException.getErrorCode() == PersistenceConstants.MYSQL_DUPLICATE_KEY
                    && userRepository.existsByEmail(user.getEmail())) {

                throw new EmailAlreadyExistsException();
            }

            throw exception;
        }
    }

    @Override
    public boolean verifyUserByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public Optional<String> findRoleNameByUserId(Long userId) {
        return userRepository.findRoleNameByUserId(userId);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userEntityMapper::toUser);
    }

    @Override
    public Optional<String> findEnabledPhoneNumberByUserIdAndRoleName(
            Long userId,
            String roleName
    ) {
        return userRepository
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        userId,
                        roleName
                );
    }

    @Override
    public Optional<String> findEmailByUserIdAndRoleName(
            Long userId,
            String roleName
    ) {

        return userRepository
                .findEmailByUserIdAndRoleName(
                        userId,
                        roleName
                );
    }
}
