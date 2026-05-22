package com.leumitdb.ibmi.profile.commands;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UpdateConnectionProfileCommandPayload(
        @NotNull UUID profileId,
        String name,
        String host,
        String defaultSchema,
        Boolean tlsEnabled,
        String ibmiUsername,
        String ibmiPassword) {}
