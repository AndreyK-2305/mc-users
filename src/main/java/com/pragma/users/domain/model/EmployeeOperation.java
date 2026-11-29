package com.pragma.users.domain.model;

import java.util.UUID;

public record EmployeeOperation(UUID id, long ownerId, long restaurantId, User employee) {
}
