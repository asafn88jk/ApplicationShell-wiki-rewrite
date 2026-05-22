package com.leumitdb.ibmi.metadata;

import com.leumitdb.catalog.MetadataCatalogRepository;
import com.leumitdb.catalog.MetadataSetInputRow;
import com.leumitdb.catalog.MetadataSetKind;
import com.leumitdb.catalog.MetadataSetMemberRow;
import com.leumitdb.catalog.MetadataSetRow;
import com.leumitdb.catalog.relationships.L0RelationshipRepository.ColumnRow;
import com.leumitdb.semantic.store.SemanticGraphs;
import com.leumitdb.semantic.store.SemanticRecordStore;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class L0MetadataCatalogStore {

    private static final UUID GLOBAL_SET_ID = UUID.nameUUIDFromBytes("LEUMITDB_METADATA_GLOBAL_SET".getBytes());
    private static final String SET_TYPE = SemanticRecordStore.NS + "MetadataSet";
    private static final String INPUT_TYPE = SemanticRecordStore.NS + "MetadataSetInput";
    private static final String RELATION_TYPE = SemanticRecordStore.NS + "L0Relation";
    private static final String COLUMN_TYPE = SemanticRecordStore.NS + "L0Column";
    private static final String ACCESS_PATH_TYPE = SemanticRecordStore.NS + "L0AccessPath";
    private static final String MEMBER_TYPE = SemanticRecordStore.NS + "MetadataSetMember";
    private static final String DIAGNOSTIC_TYPE = SemanticRecordStore.NS + "L0Diagnostic";

    private final SemanticRecordStore records;

    public L0MetadataCatalogStore(SemanticRecordStore records) {
        this.records = records;
    }

    long nextGeneration() {
        return records.list(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, MetadataCatalogRepository.RelationRow.class).stream()
                .mapToLong(MetadataCatalogRepository.RelationRow::generation)
                .max()
                .orElse(0L) + 1L;
    }

    UUID upsertRelation(ResolvedSqlObject resolved, String relationKind, String sourceKind, long generation) {
        SqlName name = resolved.name();
        String stableKey = relationStableKey(name);
        UUID id = relationId(name).orElseGet(UUID::randomUUID);
        MetadataCatalogRepository.RelationRow row = new MetadataCatalogRepository.RelationRow(
                id, stableKey, name.schema(), name.name(), relationKind, sourceKind, generation);
        records.save(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, id, row);
        return id;
    }

    void replaceColumns(UUID relationId, List<ColumnMetadata> columns) {
        records.list(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, ColumnRow.class).stream()
                .filter(column -> relationId.equals(column.relationId()))
                .map(ColumnRow::id)
                .forEach(id -> records.delete(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, id));
        for (ColumnMetadata column : columns) {
            UUID id = UUID.randomUUID();
            ColumnRow row = new ColumnRow(id, relationId, calciteType(column.sourceSqlTypeName()), column.sourceSqlTypeName(),
                    isLargeObject(column.sourceSqlTypeName()), isSpecialType(column.sourceSqlTypeName()));
            records.save(SemanticGraphs.METADATA_IMPORTS, COLUMN_TYPE, id, row);
        }
    }

    UUID upsertAccessPath(UUID baseRelationId, IndexMetadata index, List<KeyMetadata> keys, long generation) {
        String stableKey = accessPathStableKey(baseRelationId, index);
        UUID id = records.findFirst(SemanticGraphs.METADATA_IMPORTS, ACCESS_PATH_TYPE, AccessPathRow.class,
                        path -> stableKey.equals(path.stableKey()))
                .map(AccessPathRow::id)
                .orElseGet(UUID::randomUUID);
        boolean usable = !keys.isEmpty() && keys.stream().allMatch(key -> key.columnName() != null && !key.columnName().isBlank());
        AccessPathRow row = new AccessPathRow(id, stableKey, baseRelationId, index.providerName().schema(), index.providerName().name(),
                index.providerKind(), index.uniqueTuple(), usable, generation);
        records.save(SemanticGraphs.METADATA_IMPORTS, ACCESS_PATH_TYPE, id, row);
        return id;
    }

    void replaceDependencies(UUID derivedRelationId, List<DependencyMetadata> dependencies) {
        // Dependencies are represented by stable relation references in Wave 2B; detailed dependency edges move to SHACL shapes in Wave 2C.
    }

    void ensureGlobalSet() {
        boolean exists = records.exists(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, MetadataSetRow.class,
                set -> set.setKind() == MetadataSetKind.GLOBAL && "GLOBAL".equals(set.name()));
        if (!exists) {
            Instant now = Instant.now();
            MetadataSetRow set = new MetadataSetRow(GLOBAL_SET_ID, MetadataSetKind.GLOBAL, "GLOBAL", "Global Metadata", null, now, now);
            records.save(SemanticGraphs.METADATA_IMPORTS, SET_TYPE, set.id(), set);
        }
    }

    void ensureMembership(UUID setId, UUID relationId, UUID accessPathId, UUID inputId) {
        if (setId == null) {
            return;
        }
        String targetKey = accessPathId == null ? relationStableKey(relationId) : accessPathStableKey(accessPathId);
        String role = accessPathId == null ? "RELATION" : "ACCESS_PATH";
        UUID id = records.findFirst(SemanticGraphs.METADATA_IMPORTS, MEMBER_TYPE, MetadataSetMemberRow.class,
                        member -> setId.equals(member.setId()) && targetKey.equals(member.memberTargetKey()))
                .map(MetadataSetMemberRow::id)
                .orElseGet(UUID::randomUUID);
        MetadataSetMemberRow member = new MetadataSetMemberRow(id, setId, relationId, accessPathId, role, targetKey,
                targetKey, null, null, null, null);
        records.save(SemanticGraphs.METADATA_IMPORTS, MEMBER_TYPE, id, member);
    }

    void markImported(UUID inputId, UUID relationId, UUID accessPathId) {
        if (inputId == null) {
            return;
        }
        records.find(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, inputId, MetadataSetInputRow.class).ifPresent(input -> {
            MetadataSetInputRow updated = new MetadataSetInputRow(input.id(), input.setId(), input.ordinalPosition(), input.sqlSchema(),
                    input.sqlName(), input.includeRelatedAccessPaths(), input.includeRelatedDerivedRelations(),
                    "IMPORTED", null, relationId, accessPathId, Instant.now());
            records.save(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, updated.id(), updated);
        });
    }

    void markMissing(MetadataInput input, String diagnosticCode, String message) {
        markInput(input, "MISSING", diagnosticCode);
        insertDiagnostic("WARN", diagnosticCode, message, input.sqlNameRef(), input.id(), null, null);
    }

    void markFailed(MetadataInput input, String diagnosticCode, String message) {
        markInput(input, "FAILED", diagnosticCode);
        insertDiagnostic("ERROR", diagnosticCode, message, input.sqlNameRef(), input.id(), null, null);
    }

    Optional<UUID> relationId(SqlName name) {
        String stableKey = relationStableKey(name);
        return records.findFirst(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, MetadataCatalogRepository.RelationRow.class,
                        row -> stableKey.equals(row.stableKey()))
                .map(MetadataCatalogRepository.RelationRow::id);
    }

    private void markInput(MetadataInput input, String status, String diagnosticCode) {
        if (input.id() == null) {
            return;
        }
        records.find(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, input.id(), MetadataSetInputRow.class).ifPresent(row -> {
            MetadataSetInputRow updated = new MetadataSetInputRow(row.id(), row.setId(), row.ordinalPosition(), row.sqlSchema(), row.sqlName(),
                    row.includeRelatedAccessPaths(), row.includeRelatedDerivedRelations(), status, diagnosticCode, null, null, row.lastImportedAt());
            records.save(SemanticGraphs.METADATA_IMPORTS, INPUT_TYPE, updated.id(), updated);
        });
    }

    private void insertDiagnostic(String severity, String diagnosticCode, String message, SqlName sqlName, UUID inputId, UUID relationId, UUID accessPathId) {
        DiagnosticRow row = new DiagnosticRow(UUID.randomUUID(), severity, diagnosticCode, message, sqlName.schema(), sqlName.name(), inputId, relationId, accessPathId, Instant.now());
        records.save(SemanticGraphs.METADATA_IMPORTS, DIAGNOSTIC_TYPE, row.id(), row);
    }

    private static String relationStableKey(SqlName name) {
        return "RELATION:" + name.qualifiedName();
    }

    private String relationStableKey(UUID relationId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, RELATION_TYPE, relationId, MetadataCatalogRepository.RelationRow.class)
                .map(MetadataCatalogRepository.RelationRow::stableKey)
                .orElse("RELATION:" + relationId);
    }

    private static String accessPathStableKey(UUID baseRelationId, IndexMetadata index) {
        return "ACCESS_PATH:" + baseRelationId + ":" + index.providerName().qualifiedName() + ":" + index.providerKind();
    }

    private String accessPathStableKey(UUID accessPathId) {
        return records.find(SemanticGraphs.METADATA_IMPORTS, ACCESS_PATH_TYPE, accessPathId, AccessPathRow.class)
                .map(AccessPathRow::stableKey)
                .orElse("ACCESS_PATH:" + accessPathId);
    }

    private static String normalize(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Identifier is required");
        }
        return normalized;
    }

    private static String calciteType(String type) {
        String normalized = normalize(type);
        if (normalized.startsWith("DEC")) {
            return "DECIMAL";
        }
        if (normalized.startsWith("VARCHAR")) {
            return "VARCHAR";
        }
        if (normalized.startsWith("CHAR")) {
            return "CHAR";
        }
        return normalized;
    }

    private static boolean isLargeObject(String type) {
        String normalized = type == null ? "" : type.toUpperCase();
        return normalized.contains("CLOB") || normalized.contains("BLOB");
    }

    private static boolean isSpecialType(String type) {
        String normalized = type == null ? "" : type.toUpperCase();
        return normalized.contains("DECFLOAT") || normalized.contains("BOOLEAN");
    }

    public record AccessPathRow(UUID id, String stableKey, UUID baseRelationId, String providerSqlSchema, String providerSqlName,
                                String providerKind, boolean uniqueTuple, boolean usable, long generation) {}
    public record DiagnosticRow(UUID id, String severity, String diagnosticCode, String message, String sqlSchema, String sqlName,
                                UUID inputId, UUID relationId, UUID accessPathId, Instant createdAt) {}
}
