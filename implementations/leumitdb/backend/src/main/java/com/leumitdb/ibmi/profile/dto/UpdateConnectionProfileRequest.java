package com.leumitdb.ibmi.profile.dto;

public record UpdateConnectionProfileRequest(
        String name,
        String host,
        String defaultSchema,
        Boolean tlsEnabled,
        String ibmiUsername,
        String ibmiPassword) {}
