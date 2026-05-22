package com.leumitdb.vdb.l1.validate;

import java.util.List;

public record L1ValidationReport(
        boolean valid,
        List<L1ValidationIssue> issues) {

    public L1ValidationReport {
        issues = issues == null ? List.of() : List.copyOf(issues);
    }

    public static L1ValidationReport ok() {
        return new L1ValidationReport(true, List.of());
    }

    public static L1ValidationReport fromIssues(List<L1ValidationIssue> issues) {
        return new L1ValidationReport(issues == null || issues.isEmpty(), issues);
    }
}
