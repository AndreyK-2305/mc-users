package com.pragma.users.application.dto.request;

import com.pragma.users.application.constants.ApplicationErrorMessages;
import com.pragma.users.application.constants.ValidationConstants;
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

    @NotBlank(message = ApplicationErrorMessages.NAME_REQUIRED)
    private String name;

    @NotBlank(message = ApplicationErrorMessages.LAST_NAME_REQUIRED)
    private String lastName;

    @NotBlank(message = ApplicationErrorMessages.DOCUMENT_NUMBER_REQUIRED)
    @Pattern(
            regexp = ValidationConstants.DOCUMENT_NUMBER_PATTERN,
            message = ApplicationErrorMessages.DOCUMENT_NUMBER_DIGITS_ONLY
    )
    private String documentNumber;

    @NotBlank(message = ApplicationErrorMessages.PHONE_NUMBER_REQUIRED)
    @Size(max = ValidationConstants.MAX_PHONE_NUMBER_LENGTH, message = ApplicationErrorMessages.PHONE_NUMBER_TOO_LONG)
    @Pattern(
            regexp = ValidationConstants.PHONE_NUMBER_PATTERN,
            message = ApplicationErrorMessages.INVALID_PHONE_NUMBER_FORMAT
    )
    private String phoneNumber;

    @NotNull(message = ApplicationErrorMessages.BIRTH_DATE_REQUIRED)
    private LocalDate birthDate;

    @NotBlank(message = ApplicationErrorMessages.EMAIL_REQUIRED)
    @Email(message = ApplicationErrorMessages.INVALID_EMAIL_FORMAT)
    private String email;

    @NotBlank(message = ApplicationErrorMessages.PASSWORD_REQUIRED)
    @BcryptPasswordLength
    private String password;
}
