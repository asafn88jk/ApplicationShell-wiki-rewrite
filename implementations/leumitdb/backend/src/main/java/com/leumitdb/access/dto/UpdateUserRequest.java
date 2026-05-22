package com.leumitdb.access.dto;

import jakarta.validation.constraints.AssertTrue;

public record UpdateUserRequest(String password, Boolean enabled, Boolean admin) {

    @AssertTrue(message = "At least one user field must be supplied")
    public boolean hasAtLeastOneField() {
        return password != null || enabled != null || admin != null;
    }
}
