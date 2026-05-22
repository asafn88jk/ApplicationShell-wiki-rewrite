package com.leumitdb.api.catalog;

import java.util.UUID;

public record MetadataSetMemberView(
        UUID id,
        UUID relationId,
        UUID accessPathId,
        String memberRole,
        String memberTargetKey,
        String stableKey,
        String sqlSchema,
        String sqlName,
        String relationKind,
        String sourceKind) {}
