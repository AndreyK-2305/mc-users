package com.pragma.users.application.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EmployeeActivationRequestDto(@NotNull @Positive Long restaurantId) {

    @JsonSetter("ownerId")
    @Schema(hidden = true)
    public void rejectOwnerId(Object ignored) {
        throw new IllegalArgumentException("ownerId must come from the authenticated token");
    }
}
