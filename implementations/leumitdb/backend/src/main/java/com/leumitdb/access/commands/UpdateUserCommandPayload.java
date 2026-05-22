package com.leumitdb.access.commands;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UpdateUserCommandPayload(
        @NotNull UUID userId,
        String password,
        Boolean enabled,
        Boolean admin) {
    @AssertTrue(message = "At least one user field must be supplied")
    public boolean hasAtLeastOneField() { return password != null || enabled != null || admin != null; }
}
