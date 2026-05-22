package com.leumitdb.vdb;

import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.catalog.relationships.L0RelationshipRepository.ColumnRow;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualFieldDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualObjectDraft;
import com.leumitdb.vdb.VirtualDatabaseDraft.VirtualSchemaDraft;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualFieldSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualObjectSnapshot;
import com.leumitdb.vdb.VirtualDatabaseSnapshot.VirtualSchemaSnapshot;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class VirtualDatabaseRepository {
    private static final String VDB_TYPE = SemanticRecordStore.NS + "VirtualDatabase";
    private static final String L0_RELATION_TYPE = SemanticRecordStore.NS + "L0Relation";
    private static final String COLUMN_TYPE = SemanticRecordStore.NS + "L0Column";

    private final SemanticRecordStore records;

    public VirtualDatabaseRepository(SemanticRecordStore records) {
        this.records = records;
    }

    public VirtualDatabaseSnapshot createDatabase(String name, String displayName, String description, UUID userId) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        VirtualDatabaseSnapshot snapshot = new VirtualDatabaseSnapshot(id, name, displayName, description, 0, now, now, List.of());
        return records.save(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, id, snapshot);
    }

    public List<VirtualDatabaseSnapshot> listSnapshots() {
        return records.list(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, VirtualDatabaseSnapshot.class).stream()
                .sorted(Comparator.comparing(VirtualDatabaseSnapshot::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<VirtualDatabaseSnapshot> findSnapshot(UUID databaseId) {
        return records.find(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, databaseId, VirtualDatabaseSnapshot.class);
    }

    public void deleteDatabase(UUID databaseId) {
        records.delete(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, databaseId);
    }

    public boolean relationExists(UUID relationId) {
        return records.existsById(SemanticGraphs.METADATA_IMPORTS, L0_RELATION_TYPE, relationId);
    }

    public boolean columnExists(UUID columnId) {
        return records.existsById(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, columnId);
    }

    public boolean columnBelongsToRelation(UUID columnId, UUID relationId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, columnId, ColumnRow.class)
                .map(column -> relationId != null && relationId.equals(column.relationId()))
                .orElse(false);
    }

    public void replaceModel(UUID databaseId, VirtualDatabaseDraft draft) {
        VirtualDatabaseSnapshot current = findSnapshot(databaseId).orElseThrow();
        Instant now = Instant.now();
        List<VirtualSchemaSnapshot> schemas = (draft.schemas() == null ? List.<VirtualSchemaDraft>of() : draft.schemas()).stream()
                .map(this::toSchemaSnapshot)
                .toList();
        VirtualDatabaseSnapshot updated = new VirtualDatabaseSnapshot(
                current.id(), current.name(), current.displayName(), current.description(), current.modelVersion() + 1, current.createdAt(), now, schemas);
        records.save(SemanticGraphs.VDB_WORKING_STATE, VDB_TYPE, databaseId, updated);
    }

    static String normalizeSqlIdentifier(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("SQL identifier is required");
        }
        return normalized;
    }

    private VirtualSchemaSnapshot toSchemaSnapshot(VirtualSchemaDraft schema) {
        UUID schemaId = UUID.randomUUID();
        List<VirtualObjectSnapshot> objects = (schema.objects() == null ? List.<VirtualObjectDraft>of() : schema.objects()).stream()
                .map(this::toObjectSnapshot)
                .toList();
        return new VirtualSchemaSnapshot(schemaId, normalizeSqlIdentifier(schema.name()), blankToNull(schema.displayName()), blankToNull(schema.description()), 1, objects);
    }

    private VirtualObjectSnapshot toObjectSnapshot(VirtualObjectDraft object) {
        UUID objectId = UUID.randomUUID();
        String modelLayer = normalizeLayer(object.modelLayer());
        boolean avaticaExposed = !"L1".equals(modelLayer);
        List<VirtualFieldSnapshot> fields = (object.fields() == null ? List.<VirtualFieldDraft>of() : object.fields()).stream()
                .map(field -> toFieldSnapshot(field, modelLayer))
                .toList();
        return new VirtualObjectSnapshot(objectId, modelLayer, normalizeSqlIdentifier(object.name()), normalizeObjectKind(object.objectKind()),
                "L1".equals(modelLayer) ? object.sourceRelationId() : null,
                "L1".equals(modelLayer) ? null : object.calciteSql().trim(),
                avaticaExposed,
                1,
                fields);
    }

    private VirtualFieldSnapshot toFieldSnapshot(VirtualFieldDraft field, String modelLayer) {
        return new VirtualFieldSnapshot(UUID.randomUUID(), normalizeSqlIdentifier(field.name()),
                "L1".equals(modelLayer) ? field.sourceColumnId() : null,
                "L1".equals(modelLayer) ? null : blankToNull(field.expression()),
                1);
    }

    private static String normalizeLayer(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (!normalized.equals("L1") && !normalized.equals("L2") && !normalized.equals("L3")) {
            throw new IllegalArgumentException("Model layer must be L1, L2, or L3");
        }
        return normalized;
    }

    private static String normalizeObjectKind(String value) {
        String normalized = value == null || value.isBlank() ? "VIEW" : value.trim().toUpperCase();
        if (!normalized.equals("TABLE") && !normalized.equals("VIEW") && !normalized.equals("SAVED_SQL_VIEW")) {
            throw new IllegalArgumentException("Object kind must be TABLE, VIEW, or SAVED_SQL_VIEW");
        }
        return normalized;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
