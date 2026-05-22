package com.leumitdb.api.vdb;

public record CreateVirtualDatabaseRequest(
        String name,
        String displayName,
        String description) {}
