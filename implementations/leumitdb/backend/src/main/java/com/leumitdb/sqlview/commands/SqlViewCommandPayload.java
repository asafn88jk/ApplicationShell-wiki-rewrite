package com.leumitdb.sqlview.commands;

import com.leumitdb.api.vdb.VirtualDatabaseModelRequest;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SqlViewCommandPayload(
        @NotNull UUID databaseId,
        String schemaName,
        String viewName,
        String newName,
        String targetSchemaName,
        String sql,
        VirtualDatabaseModelRequest model) {}
