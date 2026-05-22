package com.leumitdb.catalog;

import java.time.Instant;
import java.util.UUID;

public record MetadataSetRow(
        UUID id,
        MetadataSetKind setKind,
        String name,
        String displayName,
        String description,
        Instant createdAt,
        Instant updatedAt) {}
