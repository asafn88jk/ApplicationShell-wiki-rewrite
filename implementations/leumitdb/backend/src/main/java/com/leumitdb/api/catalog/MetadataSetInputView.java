package com.leumitdb.api.catalog;

import java.time.Instant;
import java.util.UUID;

public record MetadataSetInputView(
        UUID id,
        int ordinalPosition,
        String sqlSchema,
        String sqlName,
        boolean includeRelatedAccessPaths,
        boolean includeRelatedDerivedRelations,
        String lastStatus,
        String lastDiagnosticCode,
        UUID lastTargetRelationId,
        UUID lastTargetAccessPathId,
        Instant lastImportedAt) {}
