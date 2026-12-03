package com.pragma.users.application.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.pragma.users.application.constants.ApplicationErrorMessages;
import com.pragma.users.application.constants.UserFieldNames;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EmployeeActivationRequestDto(@NotNull @Positive Long restaurantId) {

    @JsonSetter(UserFieldNames.OWNER_ID)
    @Schema(hidden = true)
    public void rejectOwnerId(Object ignored) {
        throw new IllegalArgumentException(ApplicationErrorMessages.OWNER_ID_MUST_COME_FROM_TOKEN);
    }
}
