package com.leumitdb.ibmi.profile.dto;

public record CreateConnectionProfileRequest(
        String name,
        String host,
        String defaultSchema,
        boolean tlsEnabled,
        String ibmiUsername,
        String ibmiPassword) {}
