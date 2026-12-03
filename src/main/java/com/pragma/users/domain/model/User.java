package com.pragma.users.domain.model;

import com.pragma.users.domain.constants.UserConstants;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class User {
    private Long id;
    private String name;
    private String lastName;
    private String documentNumber;
    private String phoneNumber;
    private LocalDate birthDate;
    private String email;
    private String password;
    private Role role;
    private boolean enabled = true;

    public User(    //Constructor for existing users
            String name,
            String lastName,
            String documentNumber,
            String phoneNumber,
            LocalDate birthDate,
            String email,
            String password,
            Role role
    ) {
        this.name = name;
        this.lastName = lastName;
        this.documentNumber = documentNumber;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public boolean isAdult(){
        return birthDate != null && !birthDate.plusYears(UserConstants.MINIMUM_ADULT_AGE).isAfter(LocalDate.now());
    }
}
