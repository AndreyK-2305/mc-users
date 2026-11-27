package com.pragma.users.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.pragma.users.application.validation.BcryptPasswordLength;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OwnerRequestDto {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Document number is required")
    @Pattern(
            regexp = "^[0-9]+$",
            message = "Document number must contain only digits"
    )
    private String documentNumber;

    @NotBlank(message = "Phone number is required")
    @Size(max = 13, message = "Phone number must not exceed 13 characters")
    @Pattern(
            regexp = "^\\+?[0-9]+$",
            message = "Invalid phone number format"
    )
    private String phoneNumber;

    @NotNull(message = "Birth date is required")
    private LocalDate birthDate;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @BcryptPasswordLength
    private String password;
}