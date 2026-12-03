package com.pragma.users.infrastructure.out.jpa.entity;

import com.pragma.users.infrastructure.constants.PersistenceConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = PersistenceConstants.EMPLOYEE_OPERATIONS_TABLE)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeOperationEntity {

    @Id
    @Column(name = PersistenceConstants.OPERATION_ID_COLUMN, length = PersistenceConstants.OPERATION_ID_LENGTH)
    private String id;

    @Column(name = PersistenceConstants.OWNER_ID_COLUMN, nullable = false, updatable = false)
    private long ownerId;

    @Column(name = PersistenceConstants.RESTAURANT_ID_COLUMN, nullable = false, updatable = false)
    private long restaurantId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = PersistenceConstants.EMPLOYEE_ID_COLUMN, nullable = false, unique = true, updatable = false)
    private UserEntity employee;
}
