package com.leumitdb.ibmi.runtime;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record RuntimeConnectionCheckOutput(
        List<ConnectionCheckStep> steps,
        List<ConnectionCheckLogEntry> logs,
        String effectiveJdbcUrl,
        Map<String, String> effectiveJdbcProperties,
        long elapsedMs) {

    public static RuntimeConnectionCheckOutput success(String jdbcUrl, Map<String, String> effectiveJdbcProperties) {
        Instant now = Instant.now();
        Map<String, String> redactedProperties = RuntimeConnectionCheckRedaction.redactProperties(effectiveJdbcProperties);
        return new RuntimeConnectionCheckOutput(
                List.of(new ConnectionCheckStep(
                        "validation",
                        ConnectionCheckStatus.SUCCEEDED,
                        "JDBC validation succeeded",
                        now,
                        now,
                        0)),
                List.of(new ConnectionCheckLogEntry(
                        UUID.randomUUID().toString(),
                        "success",
                        "jt400",
                        "JDBC connection validated through " + RuntimeConnectionCheckRedaction.redactSecrets(jdbcUrl),
                        now,
                        true)),
                RuntimeConnectionCheckRedaction.redactSecrets(jdbcUrl),
                redactedProperties,
                0);
    }
}
