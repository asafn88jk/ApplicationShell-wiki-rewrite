package com.leumitdb.ibmi.runtime;

import java.time.Instant;

public record ConnectionCheckLogEntry(
        String id,
        String level,
        String source,
        String message,
        Instant timestamp,
        boolean redacted) {}
