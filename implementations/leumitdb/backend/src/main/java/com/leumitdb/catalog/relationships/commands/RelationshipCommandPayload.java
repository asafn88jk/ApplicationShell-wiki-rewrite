package com.leumitdb.catalog.relationships.commands;

import com.leumitdb.catalog.relationships.L0RelationshipDraft;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RelationshipCommandPayload(
        UUID relationshipId,
        @NotBlank String kind,
        @NotNull UUID sourceObjectId,
        @NotNull UUID targetObjectId,
        @NotEmpty java.util.List<L0RelationshipDraft.ColumnPairDraft> columnPairs,
        @NotBlank String cardinality,
        @NotBlank String status) {
    L0RelationshipDraft toDraft() {
        return new L0RelationshipDraft(kind, sourceObjectId, targetObjectId, columnPairs, cardinality, status);
    }
    public record IdOnly(@NotNull UUID relationshipId) {}
}
