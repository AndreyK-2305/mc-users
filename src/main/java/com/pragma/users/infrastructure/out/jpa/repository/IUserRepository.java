package com.pragma.users.infrastructure.out.jpa.repository;

import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface IUserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByEmail(String email);

    @Query("""
            SELECT u.role.name
            FROM UserEntity u
            WHERE u.id = :userId
            """)
    Optional<String> findRoleNameByUserId(
            @Param("userId") Long userId
    );
    @EntityGraph(attributePaths = "role")
    Optional<UserEntity> findByEmail(String email);
}