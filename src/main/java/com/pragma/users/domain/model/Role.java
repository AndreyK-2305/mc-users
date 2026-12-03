package com.pragma.users.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Role {
    private Long id;
    private String name;
    private String description;


    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
