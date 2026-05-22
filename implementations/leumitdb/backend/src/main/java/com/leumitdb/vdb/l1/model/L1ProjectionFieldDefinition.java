package com.leumitdb.vdb.l1.model;

import java.util.List;

public record L1ProjectionFieldDefinition(
        String fieldId,
        String displayName,
        String publicationColumnName,
        String calciteType,
        String nativeType,
        boolean nullable,
        List<L1FieldSourceRef> sourceFieldRefs,
        String transformExpression,
        L1FieldSelectionReason selectionReason) {

    public L1ProjectionFieldDefinition {
        sourceFieldRefs = sourceFieldRefs == null ? List.of() : List.copyOf(sourceFieldRefs);
    }
}
