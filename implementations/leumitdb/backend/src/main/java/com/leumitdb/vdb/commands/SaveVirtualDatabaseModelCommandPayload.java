package com.leumitdb.vdb.commands;

import com.leumitdb.vdb.VirtualDatabaseDraft;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SaveVirtualDatabaseModelCommandPayload(@NotNull UUID databaseId, VirtualDatabaseDraft model) {}
