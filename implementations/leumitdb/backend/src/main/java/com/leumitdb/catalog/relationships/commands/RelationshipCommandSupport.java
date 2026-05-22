package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.commands.*;
import com.leumitdb.catalog.relationships.*;
import java.util.List;
import java.util.Map;

final class RelationshipCommandSupport {
    private RelationshipCommandSupport() {}
    static SemanticValidationPlan plan() { return SemanticValidationPlan.required("urn:leumitdb:graph:metadata-imports", List.of("shacl/semantic-shapes.ttl")); }
    static LeumitDbCommandResultEnvelope saveResult(String message, L0RelationshipSaveResult result) {
        CommandResultFactory.Builder builder = result.issues().isEmpty()
                ? CommandResultFactory.applied(List.of("relationships"))
                : CommandResultFactory.previewed(List.of()).issues(result.issues().stream()
                    .map(issue -> ValidationIssue.semanticValidation(issue.code(), issue.message(), issue.context()))
                    .toList());
        if (result.relationship() != null) {
            builder.changedResources(List.of("relationship:" + result.relationship().id()))
                    .panel(Map.of("type", "relationship", "result", result, "relationship", result.relationship()));
        } else {
            builder.panel(Map.of("type", "relationship", "result", result));
        }
        return builder.message(message).build();
    }

    static LeumitDbCommandResultEnvelope validateResult(String message, L0RelationshipSaveResult result) {
        CommandResultFactory.Builder builder = CommandResultFactory.previewed(List.of());
        if (!result.issues().isEmpty()) {
            builder.issues(result.issues().stream()
                    .map(issue -> ValidationIssue.semanticValidation(issue.code(), issue.message(), issue.context()))
                    .toList());
        }
        if (result.relationship() != null) {
            builder.panel(Map.of("type", "relationshipValidation", "result", result, "relationship", result.relationship()));
        } else {
            builder.panel(Map.of("type", "relationshipValidation", "result", result));
        }
        return builder.message(message).build();
    }
}
