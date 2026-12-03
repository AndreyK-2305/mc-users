package com.pragma.users.infrastructure.out.jpa.entity;
import com.pragma.users.infrastructure.constants.PersistenceConstants;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = PersistenceConstants.ROLES_TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RoleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String description;
}
