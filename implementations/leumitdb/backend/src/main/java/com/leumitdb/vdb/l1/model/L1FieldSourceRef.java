package com.leumitdb.vdb.l1.model;

public record L1FieldSourceRef(
        String sourceRefId,
        String fieldName,
        String systemFieldName,
        int ordinalPosition,
        String formatLevelIdentifier,
        String sourceRef) {

    public L1FieldSourceRef(
            String sourceRefId,
            String fieldName,
            String systemFieldName,
            int ordinalPosition,
            String formatLevelIdentifier) {
        this(sourceRefId, fieldName, systemFieldName, ordinalPosition, formatLevelIdentifier, null);
    }
}
