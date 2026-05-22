package com.leumitdb.ibmi.runtime;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public record ActiveRuntimeConnectionState(
        UUID userId,
        UUID connectionProfileId,
        String connectionProfileName,
        Instant connectedAt,
        Instant lastValidatedAt)
        implements Serializable {}
