package com.leumitdb.catalog;

import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class MetadataCatalogRepository {

    private static final UUID GLOBAL_SET_ID = UUID.nameUUIDFromBytes("LEUMITDB_METADATA_GLOBAL_SET".getBytes());
    private static final String SET_TYPE = SemanticRecordStore.NS + "MetadataSet";
    private static final String INPUT_TYPE = SemanticRecordStore.NS + "MetadataSetInput";
    private static final String RELATION_TYPE = SemanticRecordStore.NS + "L0Relation";
    private static final String MEMBER_TYPE = SemanticRecordStore.NS + "MetadataSetMember";

    private final SemanticRecordStore records;

    public MetadataCatalogRepository(SemanticRecordStore records) {
        this.records = records;
    }

    public MetadataSetRow ensureGlobalSet() {
        return findByKindAndName(MetadataSetKind.GLOBAL, "GLOBAL").orElseGet(() -> {
            Instant now = Instant.now();
            MetadataSetRow set = new MetadataSetRow(GLOBAL_SET_ID, MetadataSetKind.GLOBAL, "GLOBAL", "Global Metadata", null, now, now);
            return records.save(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, set.id(), set);
        });
    }

    public MetadataSetRow createNamedSet(String name, String displayName, String description) {
        Instant now = Instant.now();
        MetadataSetRow set = new MetadataSetRow(UUID.randomUUID(), MetadataSetKind.NAMED, name, displayName, description, now, now);
        return records.save(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, set.id(), set);
    }

    public Optional<MetadataSetRow> findById(UUID id) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, id, MetadataSetRow.class);
    }

    public List<MetadataSetRow> listSets() {
        ensureGlobalSet();
        return records.list(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, MetadataSetRow.class).stream()
                .sorted(Comparator.comparing((MetadataSetRow row) -> row.setKind() == MetadataSetKind.GLOBAL ? 0 : 1)
                        .thenComparing(MetadataSetRow::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<MetadataSetInputRow> replaceInputs(UUID setId, List<MetadataSetInputDraft> drafts) {
        listInputs(setId).forEach(input -> records.delete(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, input.id()));
        for (int i = 0; i < drafts.size(); i++) {
            MetadataSetInputDraft draft = drafts.get(i);
            MetadataSetInputRow row = new MetadataSetInputRow(
                    UUID.randomUUID(), setId, i + 1, draft.sqlSchema(), draft.sqlName(),
                    draft.includeRelatedAccessPaths(), draft.includeRelatedDerivedRelations(),
                    "PENDING", null, null, null, null);
            records.save(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, row.id(), row);
        }
        return listInputs(setId);
    }

    public List<MetadataSetInputRow> listInputs(UUID setId) {
        return records.list(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, MetadataSetInputRow.class).stream()
                .filter(input -> setId != null && setId.equals(input.setId()))
                .sorted(Comparator.comparingInt(MetadataSetInputRow::ordinalPosition))
                .toList();
    }

    public UUID upsertRelation(DiscoveredRelation relation, long generation) {
        String sqlSchema = normalizeSqlIdentifier(relation.sqlSchema(), "SQL schema is required");
        String sqlName = normalizeSqlIdentifier(relation.sqlName(), "SQL name is required");
        String stableKey = relationStableKey(sqlSchema, sqlName);
        Optional<RelationRow> existing = findRelationByStableKey(stableKey);
        UUID id = existing.map(RelationRow::id).orElseGet(UUID::randomUUID);
        RelationRow row = new RelationRow(id, stableKey, sqlSchema, sqlName, relation.relationKind(), relation.sourceKind(), generation);
        records.save(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, id, row);
        return id;
    }

    public void ensureRelationMembership(UUID setId, UUID relationId, UUID inputId) {
        RelationRow relation = findRelation(relationId).orElseThrow();
        Optional<MetadataSetMemberRow> existing = records.list(SemanticGraphs.METADATA_IMPORTS, MEMBER_TYPE, MetadataSetMemberRow.class).stream()
                .filter(member -> setId.equals(member.setId()) && relation.stableKey().equals(member.memberTargetKey()))
                .findFirst();
        MetadataSetMemberRow row = new MetadataSetMemberRow(
                existing.map(MetadataSetMemberRow::id).orElseGet(UUID::randomUUID),
                setId,
                relationId,
                null,
                "RELATION",
                relation.stableKey(),
                relation.stableKey(),
                relation.sqlSchema(),
                relation.sqlName(),
                relation.relationKind(),
                relation.sourceKind());
        records.save(SemanticGraphs.METADATA_IMPORTS, MEMBER_TYPE, row.id(), row);
    }

    public void markInputImported(UUID inputId, UUID relationId) {
        records.find(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, inputId, MetadataSetInputRow.class).ifPresent(input -> {
            MetadataSetInputRow updated = new MetadataSetInputRow(input.id(), input.setId(), input.ordinalPosition(),
                    input.sqlSchema(), input.sqlName(), input.includeRelatedAccessPaths(), input.includeRelatedDerivedRelations(),
                    "IMPORTED", null, relationId, null, Instant.now());
            records.save(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, updated.id(), updated);
        });
    }

    public List<MetadataSetMemberRow> listMembers(UUID setId) {
        return records.list(SemanticGraphs.METADATA_IMPORTS, MEMBER_TYPE, MetadataSetMemberRow.class).stream()
                .filter(member -> setId != null && setId.equals(member.setId()))
                .sorted(Comparator.comparing(MetadataSetMemberRow::sqlSchema).thenComparing(MetadataSetMemberRow::sqlName))
                .toList();
    }

    public long nextImportGeneration() {
        return records.list(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, RelationRow.class).stream()
                .mapToLong(RelationRow::generation)
                .max()
                .orElse(0L) + 1L;
    }

    public static String relationStableKey(String sqlSchema, String sqlName) {
        return "RELATION:" + normalizeSqlIdentifier(sqlSchema, "SQL schema is required") + "." + normalizeSqlIdentifier(sqlName, "SQL name is required");
    }

    public static String normalizeSqlIdentifier(String value, String message) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return normalized;
    }

    private Optional<MetadataSetRow> findByKindAndName(MetadataSetKind kind, String name) {
        return records.findFirst(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, MetadataSetRow.class,
                set -> set.setKind() == kind && set.name().equals(name));
    }

    private Optional<RelationRow> findRelation(UUID relationId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, relationId, RelationRow.class);
    }

    private Optional<RelationRow> findRelationByStableKey(String stableKey) {
        return records.findFirst(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, RelationRow.class,
                row -> stableKey.equals(row.stableKey()));
    }

    public record RelationRow(UUID id, String stableKey, String sqlSchema, String sqlName, String relationKind, String sourceKind, long generation) {}
}
