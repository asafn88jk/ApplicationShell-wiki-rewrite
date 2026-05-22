package com.leumitdb.operations;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OperationProgress(
        @DecimalMin("0.0") Double value,
        @Positive Double max,
        @NotBlank String label) {}
