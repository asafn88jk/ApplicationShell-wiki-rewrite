package com.leumitdb.catalog.relationships;

import java.util.List;
import java.util.UUID;

public record L0RelationshipDeleteImpact(
        UUID objectId,
        long affectedRelationshipCount,
        List<UUID> affectedRelationshipIds) {

    static L0RelationshipDeleteImpact of(UUID objectId, List<UUID> relationshipIds) {
        return new L0RelationshipDeleteImpact(objectId, relationshipIds.size(), List.copyOf(relationshipIds));
    }
}
