package com.leumitdb.api.connections;

import java.util.UUID;

public record ApiActiveRuntimeConnectionView(
        UUID userId,
        String username,
        UUID connectionProfileId,
        String connectionProfileName) {}
