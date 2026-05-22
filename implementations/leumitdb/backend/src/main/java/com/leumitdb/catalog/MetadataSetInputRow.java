package com.leumitdb.catalog;

import java.time.Instant;
import java.util.UUID;

public record MetadataSetInputRow(
        UUID id,
        UUID setId,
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
