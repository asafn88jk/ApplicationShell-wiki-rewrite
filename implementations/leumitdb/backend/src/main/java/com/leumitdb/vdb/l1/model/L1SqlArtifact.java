package com.leumitdb.vdb.l1.model;

import java.util.List;

public record L1SqlArtifact(
        String projectionId,
        String schemaName,
        String viewName,
        String sql,
        String generatedAt,
        List<String> warnings) {

    public L1SqlArtifact {
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
    }
}
