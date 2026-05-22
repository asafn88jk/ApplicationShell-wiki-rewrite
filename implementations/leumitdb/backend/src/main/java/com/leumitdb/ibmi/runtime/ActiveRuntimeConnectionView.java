package com.leumitdb.ibmi.runtime;

import java.time.Instant;
import java.util.UUID;

public record ActiveRuntimeConnectionView(
        UUID userId,
        String username,
        UUID connectionProfileId,
        String connectionProfileName,
        Instant connectedAt,
        Instant lastValidatedAt) {}
