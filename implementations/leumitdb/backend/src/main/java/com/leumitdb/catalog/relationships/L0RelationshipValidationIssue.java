package com.leumitdb.catalog.relationships;

import java.util.Map;

public record L0RelationshipValidationIssue(
        String severity,
        String code,
        String message,
        Map<String, Object> context) {

    static L0RelationshipValidationIssue error(String code, String message, Map<String, Object> context) {
        return new L0RelationshipValidationIssue("ERROR", code, message, context == null ? Map.of() : Map.copyOf(context));
    }
}
