package com.pragma.users.application.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.pragma.users.application.constants.ApplicationErrorMessages;
import com.pragma.users.application.constants.RequestSchemaConstants;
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

import java.io.IOException;

@Getter
@Setter
@JsonIgnoreProperties({UserFieldNames.ID, UserFieldNames.ROLE, UserFieldNames.BIRTH_DATE, UserFieldNames.ENABLED})
public class CustomerRequestDto {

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
    @JsonDeserialize(using = RoleIdDeserializer.class)
    @Schema(
            type = RequestSchemaConstants.INTEGER_TYPE,
            types = RequestSchemaConstants.INTEGER_TYPE,
            format = RequestSchemaConstants.INT64_FORMAT,
            minimum = RequestSchemaConstants.POSITIVE_ID_MINIMUM,
            description = RequestSchemaConstants.CUSTOMER_ROLE_ID_DESCRIPTION
    )
    private Long roleId;

    @NotBlank @BcryptPasswordLength
    @Schema(
            accessMode = Schema.AccessMode.WRITE_ONLY,
            description = RequestSchemaConstants.PASSWORD_LENGTH_DESCRIPTION
    )
    private String password;

    static final class RoleIdDeserializer extends JsonDeserializer<Long> {

        @Override
        public Long deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            if (!parser.hasToken(JsonToken.VALUE_NUMBER_INT)) {
                return context.reportInputMismatch(Long.class, ApplicationErrorMessages.ROLE_ID_MUST_BE_INTEGER);
            }
            return parser.getLongValue();
        }
    }
}
