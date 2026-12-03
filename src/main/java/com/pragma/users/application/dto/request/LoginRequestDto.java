package com.pragma.users.application.dto.request;

import com.pragma.users.application.constants.ApplicationErrorMessages;
import com.pragma.users.application.validation.BcryptPasswordLength;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {

    @NotBlank(message = ApplicationErrorMessages.EMAIL_REQUIRED)
    @Email(message = ApplicationErrorMessages.INVALID_EMAIL_FORMAT)
    private String email;

    @NotBlank(message = ApplicationErrorMessages.PASSWORD_REQUIRED)
    @BcryptPasswordLength
    private String password;
}
