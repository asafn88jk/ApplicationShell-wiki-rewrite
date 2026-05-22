package com.leumitdb.vdb.commands;

public record CreateVirtualDatabaseCommandPayload(
        String name,
        String displayName,
        String description) {}
