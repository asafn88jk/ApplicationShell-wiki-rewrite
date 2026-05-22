package com.leumitdb.calcite.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CompiledVirtualDatabase(
        String modelVersion,
        UUID virtualDatabaseId,
        long virtualDatabaseVersion,
        String globalMetadataRevisionId,
        List<String> functionPackVersionIds,
        String defaultSchema,
        List<CompiledVirtualSchema> schemas,
        CompiledSourceRefs sourceRefs,
        CredentialPolicy credentialPolicy,
        List<CompiledDiagnostic> diagnostics,
        Instant compiledAt,
        UUID compiledByUserId) {

    public static final String CURRENT_MODEL_VERSION = "leumitdb.calcite.v1";

    public record CompiledVirtualSchema(
            String name,
            int ordinalPosition,
            List<CompiledVirtualTable> tables) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CompiledVirtualTable(
            UUID objectId,
            String name,
            String modelLayer,
            String tableKind,
            boolean avaticaExposed,
            UUID sourceRelationId,
            String sourceSqlSchema,
            String sourceSqlName,
            String calciteSql,
            List<CompiledVirtualColumn> columns,
            List<CompiledVirtualKey> keys,
            List<CompiledVirtualReference> references,
            List<CompiledVirtualIndex> indexes) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CompiledVirtualColumn(
            UUID fieldId,
            String name,
            int ordinalPosition,
            UUID sourceColumnId,
            String sourceColumnName,
            String expression,
            CompiledColumnType type) {}

    public record CompiledColumnType(
            String typeName,
            Integer length,
            Integer precision,
            Integer scale,
            boolean nullable,
            boolean largeObject,
            boolean specialType) {}

    public record CompiledVirtualKey(
            String name,
            boolean unique,
            List<String> columns,
            UUID sourceAccessPathId) {}

    public record CompiledVirtualReference(
            UUID relationshipId,
            String kind,
            UUID sourceObjectId,
            UUID targetObjectId,
            String cardinality,
            List<CompiledReferenceColumnPair> columnPairs) {}

    public record CompiledReferenceColumnPair(
            int ordinalPosition,
            UUID sourceColumnId,
            UUID targetColumnId) {}

    public record CompiledVirtualIndex(
            UUID sourceAccessPathId,
            String name,
            boolean unique,
            List<CompiledIndexColumn> columns) {}

    public record CompiledIndexColumn(
            int ordinalPosition,
            String columnName,
            String ordering,
            boolean expressionKey,
            String keyExpression) {}

    public record CompiledSourceRefs(
            List<UUID> referencedObjectIds,
            List<UUID> referencedColumnIds,
            List<UUID> referencedRelationshipIds,
            List<UUID> referencedAccessPathIds) {}

    public record CredentialPolicy(
            boolean containsIbmiCredentials,
            String connectionProfileBinding) {

        public static CredentialPolicy runtimeOnly() {
            return new CredentialPolicy(false, "runtime-only");
        }
    }

    public record CompiledDiagnostic(
            String severity,
            String code,
            String message,
            Map<String, Object> target) {}
}
