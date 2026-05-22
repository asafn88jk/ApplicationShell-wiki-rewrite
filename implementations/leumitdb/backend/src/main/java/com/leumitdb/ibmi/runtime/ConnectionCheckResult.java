package com.leumitdb.ibmi.runtime;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConnectionCheckResult(
        String operationId,
        ConnectionCheckAction action,
        UUID profileId,
        String profileName,
        String host,
        String defaultSchema,
        String ibmiUsername,
        boolean tlsEnabled,
        String effectiveJdbcUrl,
        ConnectionCheckStatus status,
        boolean success,
        String message,
        String errorCode,
        Instant startedAt,
        Instant finishedAt,
        long elapsedMs,
        List<ConnectionCheckStep> steps,
        List<ConnectionCheckLogEntry> logs,
        Map<String, String> effectiveJdbcProperties,
        String diagnosticsTarget) {}
