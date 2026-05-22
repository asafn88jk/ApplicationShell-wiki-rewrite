package com.leumitdb.catalog.relationships;

import java.util.List;
import java.util.UUID;

public record L0RelationshipSnapshot(
        UUID id,
        String kind,
        UUID sourceObjectId,
        UUID targetObjectId,
        List<ColumnPairSnapshot> columnPairs,
        String cardinality,
        String status) {

    public record ColumnPairSnapshot(int ordinal, UUID sourceColumnId, UUID targetColumnId) {}
}
