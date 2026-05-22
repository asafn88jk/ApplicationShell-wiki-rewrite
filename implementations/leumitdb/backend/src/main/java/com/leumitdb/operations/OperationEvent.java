package com.leumitdb.operations;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OperationEvent(
        long sequence,
        String type,
        String operationId,
        OperationState state,
        OperationProgress progress,
        OperationLogEntry entry,
        Map<String, Object> result,
        String errorMessage,
        String finalLog) {}
