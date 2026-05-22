package com.leumitdb.catalog.commands;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MetadataSetIdCommandPayload(@NotNull UUID setId) {}
