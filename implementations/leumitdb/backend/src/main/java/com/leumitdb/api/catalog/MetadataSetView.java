package com.leumitdb.api.catalog;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MetadataSetView(
        UUID id,
        String setKind,
        String name,
        String displayName,
        String description,
        Instant createdAt,
        Instant updatedAt,
        List<MetadataSetInputView> inputs,
        List<MetadataSetMemberView> members) {}
