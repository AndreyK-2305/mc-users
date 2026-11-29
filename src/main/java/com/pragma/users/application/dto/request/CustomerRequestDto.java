package com.pragma.users.application.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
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
@JsonIgnoreProperties({"id", "role", "birthDate", "enabled"})
public class CustomerRequestDto {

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
    @JsonDeserialize(using = RoleIdDeserializer.class)
    @Schema(type = "integer", types = "integer", format = "int64",
            minimum = "1", description = "ID of the CUSTOMER role")
    private Long roleId;

    @NotBlank @BcryptPasswordLength
    @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, description = "At most 72 UTF-8 bytes")
    private String password;

    static final class RoleIdDeserializer extends JsonDeserializer<Long> {

        @Override
        public Long deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            if (!parser.hasToken(JsonToken.VALUE_NUMBER_INT)) {
                return context.reportInputMismatch(Long.class, "roleId must be an integer");
            }
            return parser.getLongValue();
        }
    }
}
