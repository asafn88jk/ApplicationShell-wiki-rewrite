package com.leumitdb.vdb.commands;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record VirtualDatabaseIdCommandPayload(@NotNull UUID databaseId, Boolean activateAfterCompile) {}
