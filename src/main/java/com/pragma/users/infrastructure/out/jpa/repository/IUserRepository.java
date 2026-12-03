package com.pragma.users.infrastructure.out.jpa.repository;

import com.pragma.users.infrastructure.constants.PersistenceConstants;
import com.pragma.users.infrastructure.out.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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
            @Param(PersistenceConstants.USER_ID_PARAMETER) Long userId
    );
    @EntityGraph(attributePaths = PersistenceConstants.ROLE_ATTRIBUTE)
    Optional<UserEntity> findByEmail(String email);

    @Modifying
    @Query("UPDATE UserEntity account SET account.enabled = true WHERE account.id = :id AND account.enabled = false")
    void enableEmployee(@Param(PersistenceConstants.ID_PARAMETER) long employeeId);

    @Query("""
        SELECT u.phoneNumber
        FROM UserEntity u
        WHERE u.id = :userId
        AND u.role.name = :roleName
        AND u.enabled = true
        """)
    Optional<String> findEnabledPhoneNumberByUserIdAndRoleName(
            @Param(PersistenceConstants.USER_ID_PARAMETER) Long userId,
            @Param(PersistenceConstants.ROLE_NAME_PARAMETER) String roleName
    );

    @Query("""
        SELECT u.email
        FROM UserEntity u
        WHERE u.id = :userId
        AND u.role.name = :roleName
        """)
    Optional<String> findEmailByUserIdAndRoleName(
            @Param(PersistenceConstants.USER_ID_PARAMETER) Long userId,
            @Param(PersistenceConstants.ROLE_NAME_PARAMETER) String roleName
    );
}
