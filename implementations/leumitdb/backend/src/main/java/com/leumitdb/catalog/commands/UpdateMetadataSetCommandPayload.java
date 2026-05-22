package com.leumitdb.catalog.commands;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record UpdateMetadataSetCommandPayload(@NotNull UUID setId, List<MetadataSetInputCommandPayload> inputs) {}
