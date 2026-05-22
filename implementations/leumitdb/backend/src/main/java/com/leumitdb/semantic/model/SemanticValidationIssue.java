package com.leumitdb.semantic.model;

/**
 * A single SHACL validation issue mapped into a stable LeumitDB record.
 */
public record SemanticValidationIssue(
        String focusNode,
        String path,
        String message,
        String severity,
        String sourceShape) {
}
