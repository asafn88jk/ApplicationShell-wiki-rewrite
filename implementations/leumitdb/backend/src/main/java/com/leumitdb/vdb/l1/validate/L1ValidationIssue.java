package com.leumitdb.vdb.l1.validate;

public record L1ValidationIssue(
        String code,
        String severity,
        String message,
        String projectionId,
        String sourceRefId,
        String fieldId) {

    public static L1ValidationIssue error(
            String code,
            String message,
            String projectionId,
            String sourceRefId,
            String fieldId) {
        return new L1ValidationIssue(code, "ERROR", message, projectionId, sourceRefId, fieldId);
    }
}
