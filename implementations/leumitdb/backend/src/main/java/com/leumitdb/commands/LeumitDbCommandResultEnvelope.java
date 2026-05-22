package com.leumitdb.commands;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record LeumitDbCommandResultEnvelope(
        CommandStatus status,
        String message,
        List<ValidationIssue> issues,
        List<String> changed,
        List<String> changedResources,
        String operationId,
        String jobId,
        String snapshotId,
        Map<String, Object> focus,
        Map<String, Object> panel,
        Map<String, Object> dialog,
        Object toast,
        Map<String, Object> operationOverlay) {}
