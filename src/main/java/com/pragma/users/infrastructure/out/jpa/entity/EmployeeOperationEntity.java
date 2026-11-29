package com.pragma.users.infrastructure.out.jpa.entity;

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
@Table(name = "employee_creation_operations")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeOperationEntity {

    @Id
    @Column(name = "operation_id", length = 36)
    private String id;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private long ownerId;

    @Column(name = "restaurant_id", nullable = false, updatable = false)
    private long restaurantId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, unique = true, updatable = false)
    private UserEntity employee;
}
