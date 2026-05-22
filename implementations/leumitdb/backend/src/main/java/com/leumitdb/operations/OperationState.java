package com.leumitdb.operations;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OperationState(
        String operationId,
        String commandId,
        String activityId,
        String title,
        String description,
        String status,
        boolean running,
        String closePolicy,
        OperationProgress progress,
        List<OperationLogEntry> logs,
        String errorMessage,
        Map<String, Object> result,
        List<String> allowedElements,
        List<Object> actions) {}
