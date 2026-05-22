package com.leumitdb.semantic.validation;

import com.leumitdb.semantic.model.SemanticValidationIssue;
import com.leumitdb.semantic.model.SemanticValidationReport;
import java.util.List;
import org.apache.jena.graph.Node;
import org.apache.jena.shacl.ValidationReport;
import org.apache.jena.shacl.validation.ReportEntry;

/**
 * Maps Jena SHACL reports into stable records for callers and tests.
 */
public final class SemanticValidationReportMapper {

    public SemanticValidationReport map(ValidationReport report) {
        List<SemanticValidationIssue> issues = report.getEntries().stream()
                .map(this::mapEntry)
                .toList();
        return new SemanticValidationReport(report.conforms(), issues);
    }

    private SemanticValidationIssue mapEntry(ReportEntry entry) {
        return new SemanticValidationIssue(
                node(entry.focusNode()),
                path(entry.resultPath()),
                entry.message(),
                entry.severity() == null ? null : entry.severity().toString(),
                node(entry.source()));
    }

    private String node(Node node) {
        return node == null ? null : node.toString();
    }

    private String path(org.apache.jena.sparql.path.Path path) {
        return path == null ? null : path.toString();
    }
}
