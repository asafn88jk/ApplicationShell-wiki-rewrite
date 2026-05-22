package com.leumitdb.calcite.validate;

import java.util.List;

public final class QuerySafetyException extends RuntimeException {
    private final List<QuerySafetyPolicy.Diagnostic> diagnostics;

    public QuerySafetyException(List<QuerySafetyPolicy.Diagnostic> diagnostics) {
        super(diagnostics.isEmpty() ? "SQL safety validation failed." : diagnostics.getFirst().message());
        this.diagnostics = List.copyOf(diagnostics);
    }

    public List<QuerySafetyPolicy.Diagnostic> diagnostics() {
        return diagnostics;
    }
}
