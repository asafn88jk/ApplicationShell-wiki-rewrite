package com.leumitdb.graph.commands;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record GraphLayoutCommandPayload(
        @NotNull UUID databaseId,
        @NotNull UUID schemaId,
        @NotBlank String graphId,
        JsonNode nodes,
        JsonNode edges,
        JsonNode layout,
        JsonNode selection) {}
