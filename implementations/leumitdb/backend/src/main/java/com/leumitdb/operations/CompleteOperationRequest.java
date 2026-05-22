package com.leumitdb.operations;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

public record CompleteOperationRequest(
        @NotBlank String status,
        String message,
        List<String> changed,
        Map<String, Object> focus,
        Map<String, Object> panel,
        String toast,
        Map<String, Object> operationOverlay,
        String finalLog) {}
