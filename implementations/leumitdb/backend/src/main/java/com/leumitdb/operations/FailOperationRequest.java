package com.leumitdb.operations;

import jakarta.validation.constraints.NotBlank;

public record FailOperationRequest(@NotBlank String errorMessage, String finalLog) {}
