package com.pragma.users.infrastructure.out.jpa.repository;

import com.pragma.users.infrastructure.constants.PersistenceConstants;
import com.pragma.users.infrastructure.out.jpa.entity.EmployeeOperationEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IEmployeeOperationRepository extends JpaRepository<EmployeeOperationEntity, String> {

    @Override
    @EntityGraph(attributePaths = {PersistenceConstants.EMPLOYEE_ATTRIBUTE, PersistenceConstants.EMPLOYEE_ROLE_ATTRIBUTE})
    Optional<EmployeeOperationEntity> findById(String id);
}
