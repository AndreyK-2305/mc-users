package com.pragma.users.infrastructure.out.jpa.adapter;

import com.pragma.users.domain.model.EmployeeOperation;
import com.pragma.users.domain.spi.IEmployeePersistencePort;
import com.pragma.users.infrastructure.constants.PersistenceConstants;
import com.pragma.users.infrastructure.out.jpa.entity.EmployeeOperationEntity;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.out.jpa.mapper.IUserEntityMapper;
import com.pragma.users.infrastructure.out.jpa.repository.IEmployeeOperationRepository;
import com.pragma.users.infrastructure.out.jpa.repository.IUserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.SQLException;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

@Repository
public class EmployeeJpaAdapter implements IEmployeePersistencePort {

    private final IUserRepository userRepository;
    private final IEmployeeOperationRepository operationRepository;
    private final IUserEntityMapper userMapper;
    private final TransactionTemplate creationTransaction;

    @PersistenceContext
    private EntityManager entityManager;

    public EmployeeJpaAdapter(IUserRepository userRepository, IEmployeeOperationRepository operationRepository,
                              IUserEntityMapper userMapper, PlatformTransactionManager transactionManager) {
        this.userRepository = userRepository;
        this.operationRepository = operationRepository;
        this.userMapper = userMapper;
        this.creationTransaction = new TransactionTemplate(transactionManager);
        this.creationTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public Optional<EmployeeOperation> findOperation(UUID operationId) {
        return operationRepository.findById(operationId.toString())
                .map(entity -> new EmployeeOperation(operationId, entity.getOwnerId(),
                        entity.getRestaurantId(), userMapper.toUser(entity.getEmployee())));
    }

    @Override
    public OptionalLong saveEmployeeAndOperation(EmployeeOperation operation) {
        try {
            Long employeeId = creationTransaction.execute(status -> {
                UserEntity employee = userRepository.saveAndFlush(userMapper.toEntity(operation.employee()));
                entityManager.persist(new EmployeeOperationEntity(operation.id().toString(),
                        operation.ownerId(), operation.restaurantId(), employee));
                entityManager.flush();
                return employee.getId();
            });
            return OptionalLong.of(employeeId);
        } catch (RuntimeException failure) {
            if (isDuplicateKey(failure)) {
                return OptionalLong.empty();
            }
            throw failure;
        }
    }

    @Override
    @Transactional
    public void enableEmployee(long employeeId) {
        userRepository.enableEmployee(employeeId);
    }

    private boolean isDuplicateKey(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && sql.getErrorCode() == PersistenceConstants.MYSQL_DUPLICATE_KEY) {
                return true;
            }
        }
        return false;
    }
}
