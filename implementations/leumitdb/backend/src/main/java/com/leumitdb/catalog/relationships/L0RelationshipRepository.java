package com.leumitdb.catalog.relationships;

import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.catalog.relationships.L0RelationshipDraft.ColumnPairDraft;
import com.leumitdb.catalog.relationships.L0RelationshipSnapshot.ColumnPairSnapshot;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class L0RelationshipRepository {
    private static final String RELATIONSHIP_TYPE = SemanticRecordStore.NS + "L0Relationship";
    private static final String L0_RELATION_TYPE = SemanticRecordStore.NS + "L0Relation";
    private static final String COLUMN_TYPE = SemanticRecordStore.NS + "L0Column";

    private final SemanticRecordStore records;

    public L0RelationshipRepository(SemanticRecordStore records) {
        this.records = records;
    }

    public boolean relationExists(UUID relationId) {
        return records.existsById(SemanticGraphs.METADATA_IMPORTS, L0_RELATION_TYPE, relationId);
    }

    public Optional<EndpointColumn> findEndpointColumn(UUID columnId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, columnId, ColumnRow.class)
                .map(column -> new EndpointColumn(column.id(), column.relationId(), column.calciteTypeName(), column.sourceSqlTypeName(), column.largeObject(), column.specialType()));
    }

    public List<L0RelationshipSnapshot> listRelationships() {
        return records.list(SemanticGraphs.METADATA_IMPORTS, RELATIONSHIP_TYPE, L0RelationshipSnapshot.class).stream()
                .sorted(Comparator.comparing(snapshot -> snapshot.id().toString()))
                .toList();
    }


    public Optional<L0RelationshipSnapshot> findRelationship(UUID relationshipId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, RELATIONSHIP_TYPE, relationshipId, L0RelationshipSnapshot.class);
    }

    public L0RelationshipSnapshot update(UUID relationshipId, L0RelationshipDraft draft) {
        L0RelationshipSnapshot snapshot = new L0RelationshipSnapshot(
                relationshipId,
                draft.kind(),
                draft.sourceObjectId(),
                draft.targetObjectId(),
                draft.columnPairs().stream()
                        .map(pair -> new ColumnPairSnapshot(pair.ordinal(), pair.sourceColumnId(), pair.targetColumnId()))
                        .toList(),
                draft.cardinality(),
                draft.status());
        return records.save(SemanticGraphs.METADATA_IMPORTS, RELATIONSHIP_TYPE, relationshipId, snapshot);
    }

    public void deleteRelationship(UUID relationshipId) {
        records.delete(SemanticGraphs.METADATA_IMPORTS, RELATIONSHIP_TYPE, relationshipId);
    }

    public L0RelationshipSnapshot insert(L0RelationshipDraft draft) {
        UUID id = UUID.randomUUID();
        L0RelationshipSnapshot snapshot = new L0RelationshipSnapshot(
                id,
                draft.kind(),
                draft.sourceObjectId(),
                draft.targetObjectId(),
                draft.columnPairs().stream()
                        .map(pair -> new ColumnPairSnapshot(pair.ordinal(), pair.sourceColumnId(), pair.targetColumnId()))
                        .toList(),
                draft.cardinality(),
                draft.status());
        return records.save(SemanticGraphs.METADATA_IMPORTS, RELATIONSHIP_TYPE, id, snapshot);
    }

    public List<UUID> relationshipIdsForObject(UUID objectId) {
        return listRelationships().stream()
                .filter(snapshot -> objectId != null && (objectId.equals(snapshot.sourceObjectId()) || objectId.equals(snapshot.targetObjectId())))
                .map(L0RelationshipSnapshot::id)
                .toList();
    }

    public void deleteRelationships(List<UUID> relationshipIds) {
        relationshipIds.forEach(id -> records.delete(SemanticGraphs.METADATA_IMPORTS, RELATIONSHIP_TYPE, id));
    }

    public record EndpointColumn(UUID id, UUID relationId, String calciteTypeName, String sourceSqlTypeName, boolean largeObject, boolean specialType) {}
    public record ColumnRow(UUID id, UUID relationId, String calciteTypeName, String sourceSqlTypeName, boolean largeObject, boolean specialType) {}
}
