package com.leumitdb.catalog.relationships;

import java.util.List;

public record L0RelationshipSaveResult(
        String status,
        List<L0RelationshipValidationIssue> issues,
        L0RelationshipSnapshot relationship) {

    static L0RelationshipSaveResult saved(L0RelationshipSnapshot relationship) {
        return new L0RelationshipSaveResult("SAVED", List.of(), relationship);
    }

    static L0RelationshipSaveResult rejected(List<L0RelationshipValidationIssue> issues) {
        return new L0RelationshipSaveResult("REJECTED", List.copyOf(issues), null);
    }
}
