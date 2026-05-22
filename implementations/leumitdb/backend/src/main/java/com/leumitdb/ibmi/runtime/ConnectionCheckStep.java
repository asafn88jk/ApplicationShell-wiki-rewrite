package com.leumitdb.ibmi.runtime;

import java.time.Instant;

public record ConnectionCheckStep(
        String phase,
        ConnectionCheckStatus status,
        String message,
        Instant startedAt,
        Instant finishedAt,
        long elapsedMs) {}
