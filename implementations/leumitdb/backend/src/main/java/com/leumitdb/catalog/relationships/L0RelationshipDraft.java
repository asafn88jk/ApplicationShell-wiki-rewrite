package com.leumitdb.catalog.relationships;

import java.util.List;
import java.util.UUID;

public record L0RelationshipDraft(
        String kind,
        UUID sourceObjectId,
        UUID targetObjectId,
        List<ColumnPairDraft> columnPairs,
        String cardinality,
        String status) {

    public record ColumnPairDraft(int ordinal, UUID sourceColumnId, UUID targetColumnId) {}
}
