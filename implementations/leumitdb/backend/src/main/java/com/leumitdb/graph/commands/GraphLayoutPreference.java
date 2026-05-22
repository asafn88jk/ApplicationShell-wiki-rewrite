package com.leumitdb.graph.commands;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.UUID;

public record GraphLayoutPreference(
        UUID id,
        UUID databaseId,
        UUID schemaId,
        String graphId,
        JsonNode layout,
        Instant updatedAt) {}
