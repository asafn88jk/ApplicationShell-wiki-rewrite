package com.leumitdb.vdb.l1.model;

import java.time.Instant;
import java.util.List;

public record L1ProjectionDefinition(
        String projectionId,
        String displayName,
        String description,
        List<String> areaIds,
        String publicationName,
        L1ProjectionKind projectionKind,
        List<L1ProjectionSourceRef> sourceRefs,
        List<L1ProjectionFieldDefinition> fields,
        Instant createdAt,
        Instant updatedAt) {

    public L1ProjectionDefinition {
        areaIds = areaIds == null ? List.of() : List.copyOf(areaIds);
        sourceRefs = sourceRefs == null ? List.of() : List.copyOf(sourceRefs);
        fields = fields == null ? List.of() : List.copyOf(fields);
    }

    public L1ProjectionDefinition(
            String projectionId,
            String displayName,
            String description,
            String publicationName,
            L1ProjectionKind projectionKind,
            List<L1ProjectionSourceRef> sourceRefs,
            List<L1ProjectionFieldDefinition> fields,
            Instant createdAt,
            Instant updatedAt) {
        this(projectionId, displayName, description, List.of(), publicationName, projectionKind,
                sourceRefs, fields, createdAt, updatedAt);
    }
}
