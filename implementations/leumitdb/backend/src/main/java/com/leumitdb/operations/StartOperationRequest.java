package com.leumitdb.operations;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record StartOperationRequest(
        @NotBlank String commandId,
        @NotBlank String activityId,
        @NotBlank String title,
        String description,
        @Valid OperationProgress progress) {}
