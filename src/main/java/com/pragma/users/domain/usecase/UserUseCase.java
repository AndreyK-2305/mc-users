package com.pragma.users.domain.usecase;

import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.exception.InvalidCustomerRoleException;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.spi.IPasswordEncodePort;
import com.pragma.users.domain.spi.IRolePersistencePort;
import com.pragma.users.domain.exception.EmailAlreadyExistsException;
import com.pragma.users.domain.exception.UnderAgeUserException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.domain.api.IUserServicePort;
import com.pragma.users.domain.exception.InvalidCustomerIdException;
import com.pragma.users.domain.exception.InvalidEmployeeIdException;

public class UserUseCase implements IUserServicePort {

    private final  IUserPersistencePort userPersistencePort;
    private final IRolePersistencePort rolePersistencePort;
    private final  IPasswordEncodePort passwordEncodePort;

    private static final String OWNER_ROLE = "OWNER";   //Constant to reference Owner Role may change
    private static final String CUSTOMER_ROLE = "CUSTOMER";
    private static final String EMPLOYEE_ROLE = "EMPLOYEE";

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
    public void createCustomer(User user, Long roleId) {
        Role role = rolePersistencePort.findRoleById(roleId)
                .filter(found -> CUSTOMER_ROLE.equals(found.getName()))
                .orElseThrow(InvalidCustomerRoleException::new);

        if (userPersistencePort.verifyUserByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException();
        }

        user.setRole(role);
        user.setPassword(passwordEncodePort.encode(user.getPassword()));
        user.setEnabled(true);
        userPersistencePort.saveUser(user);
    }

    @Override
    public String getUserRole(Long userId) {
        return userPersistencePort.findRoleNameByUserId(userId)
                .orElseThrow(UserNotFoundException::new);
    }

    @Override
    public String getCustomerPhoneNumber(Long customerId) {

        if (customerId == null || customerId <= 0) {
            throw new InvalidCustomerIdException();
        }

        return userPersistencePort
                .findEnabledPhoneNumberByUserIdAndRoleName(
                        customerId,
                        CUSTOMER_ROLE
                )
                .orElseThrow(UserNotFoundException::new);
    }

    @Override
    public String getCustomerEmail(Long customerId) {

        if (customerId == null || customerId <= 0) {
            throw new InvalidCustomerIdException();
        }

        return findEmailByRole(customerId, CUSTOMER_ROLE);
    }

    @Override
    public String getEmployeeEmail(Long employeeId) {

        if (employeeId == null || employeeId <= 0) {
            throw new InvalidEmployeeIdException();
        }

        return findEmailByRole(employeeId, EMPLOYEE_ROLE);
    }

    private String findEmailByRole(
            Long userId,
            String roleName
    ) {

        return userPersistencePort
                .findEmailByUserIdAndRoleName(
                        userId,
                        roleName
                )
                .orElseThrow(UserNotFoundException::new);
    }
}
