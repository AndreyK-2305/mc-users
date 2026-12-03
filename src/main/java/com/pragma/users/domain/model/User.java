package com.pragma.users.domain.model;

import com.pragma.users.domain.constants.UserConstants;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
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

    @Builder.Default
    private boolean enabled = true;

    public boolean isAdult(){
        return birthDate != null && !birthDate.plusYears(UserConstants.MINIMUM_ADULT_AGE).isAfter(LocalDate.now());
    }
}
