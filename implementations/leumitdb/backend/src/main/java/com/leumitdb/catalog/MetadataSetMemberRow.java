package com.leumitdb.catalog;

import java.util.UUID;

public record MetadataSetMemberRow(
        UUID id,
        UUID setId,
        UUID relationId,
        UUID accessPathId,
        String memberRole,
        String memberTargetKey,
        String stableKey,
        String sqlSchema,
        String sqlName,
        String relationKind,
        String sourceKind) {}
