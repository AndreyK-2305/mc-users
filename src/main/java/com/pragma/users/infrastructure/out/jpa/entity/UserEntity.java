package com.pragma.users.infrastructure.out.jpa.entity;

import com.pragma.users.infrastructure.constants.PersistenceConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = PersistenceConstants.USERS_TABLE)
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = PersistenceConstants.LAST_NAME_COLUMN, nullable = false)
    private String lastName;

    @Column(name = PersistenceConstants.DOCUMENT_NUMBER_COLUMN, nullable = false)
    private String documentNumber;

    @Column(name = PersistenceConstants.PHONE_NUMBER_COLUMN, nullable = false, length = PersistenceConstants.PHONE_NUMBER_COLUMN_LENGTH)
    private String phoneNumber;

    @Column(name = PersistenceConstants.BIRTH_DATE_COLUMN)
    private LocalDate birthDate;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = PersistenceConstants.ROLE_ID_COLUMN, nullable = false)
    private RoleEntity role;

    public UserEntity(Long id, String name, String lastName, String documentNumber,
                      String phoneNumber, LocalDate birthDate, String email,
                      String password, RoleEntity role) {
        this.id = id;
        this.name = name;
        this.lastName = lastName;
        this.documentNumber = documentNumber;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
