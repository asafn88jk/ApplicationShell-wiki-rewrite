package com.leumitdb.semantic.model;

import java.util.List;

/**
 * Result of validating a semantic graph against SHACL shapes.
 */
public record SemanticValidationReport(boolean conforms, List<SemanticValidationIssue> issues) {

    public SemanticValidationReport {
        issues = issues == null ? List.of() : List.copyOf(issues);
    }
}
