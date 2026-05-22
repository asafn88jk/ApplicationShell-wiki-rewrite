package com.leumitdb.operations;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OperationLogRequest(
        @NotBlank String message,
        @Pattern(regexp = "info|success|error") String level) {}
