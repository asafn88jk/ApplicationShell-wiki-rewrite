package com.leumitdb.ibmi.profile.dto;

import java.util.UUID;

public record ConnectionProfileView(
        UUID id,
        UUID ownerUserId,
        String ownerUsername,
        String name,
        String host,
        String defaultSchema,
        boolean tlsEnabled,
        String ibmiUsername,
        boolean passwordSet,
        boolean activeRuntimeConnection) {}
