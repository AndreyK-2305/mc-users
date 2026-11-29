package com.pragma.users.application.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.pragma.users.application.validation.BcryptPasswordLength;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeRequestDto {

    @NotNull @Positive
    private Long restaurantId;

    @NotBlank @Size(max = 255)
    private String name;

    @NotBlank @Size(max = 255)
    private String lastName;

    @NotBlank @Size(max = 255) @Pattern(regexp = "^\\d+$")
    private String documentNumber;

    @NotBlank @Size(max = 13) @Pattern(regexp = "^\\+?\\d+$")
    private String phoneNumber;

    @NotBlank @Email @Size(max = 255)
    private String email;

    @NotNull @Positive
    private Long roleId;

    @NotBlank @BcryptPasswordLength
    private String password;

    @JsonSetter("ownerId")
    @Schema(hidden = true)
    public void rejectOwnerId(Object ignored) {
        throw new IllegalArgumentException("ownerId must come from the authenticated token");
    }
}
