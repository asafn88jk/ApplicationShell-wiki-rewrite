package com.leumitdb.vdb;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record VirtualDatabaseSnapshot(
        UUID id,
        String name,
        String displayName,
        String description,
        long modelVersion,
        Instant createdAt,
        Instant updatedAt,
        List<VirtualSchemaSnapshot> schemas) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record VirtualSchemaSnapshot(
            UUID id,
            String name,
            String displayName,
            String description,
            int ordinalPosition,
            List<VirtualObjectSnapshot> objects) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record VirtualObjectSnapshot(
            UUID id,
            String modelLayer,
            String name,
            String objectKind,
            UUID sourceRelationId,
            String calciteSql,
            boolean avaticaExposed,
            int ordinalPosition,
            List<VirtualFieldSnapshot> fields) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record VirtualFieldSnapshot(
            UUID id,
            String name,
            UUID sourceColumnId,
            String expression,
            int ordinalPosition) {}
}
