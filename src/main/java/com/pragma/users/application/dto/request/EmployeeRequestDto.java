package com.pragma.users.application.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.pragma.users.application.constants.ApplicationErrorMessages;
import com.pragma.users.application.constants.UserFieldNames;
import com.pragma.users.application.constants.ValidationConstants;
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

    @NotBlank @Size(max = ValidationConstants.MAX_TEXT_LENGTH)
    private String name;

    @NotBlank @Size(max = ValidationConstants.MAX_TEXT_LENGTH)
    private String lastName;

    @NotBlank
    @Size(max = ValidationConstants.MAX_TEXT_LENGTH)
    @Pattern(regexp = ValidationConstants.DOCUMENT_NUMBER_PATTERN)
    private String documentNumber;

    @NotBlank
    @Size(max = ValidationConstants.MAX_PHONE_NUMBER_LENGTH)
    @Pattern(regexp = ValidationConstants.PHONE_NUMBER_PATTERN)
    private String phoneNumber;

    @NotBlank @Email @Size(max = ValidationConstants.MAX_TEXT_LENGTH)
    private String email;

    @NotNull @Positive
    private Long roleId;

    @NotBlank @BcryptPasswordLength
    private String password;

    @JsonSetter(UserFieldNames.OWNER_ID)
    @Schema(hidden = true)
    public void rejectOwnerId(Object ignored) {
        throw new IllegalArgumentException(ApplicationErrorMessages.OWNER_ID_MUST_COME_FROM_TOKEN);
    }
}
