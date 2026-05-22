package com.leumitdb.ibmi.metadata;

import java.util.List;
import java.util.UUID;

enum ImportBranch {
    BASE_RELATION,
    DERIVED_RELATION,
    ACCESS_PATH_PROVIDER,
    NON_IMPORTABLE
}

enum L0ImportStatus {
    IMPORTED,
    MISSING,
    FAILED
}

record SqlName(String schema, String name) {
    SqlName {
        schema = normalize(schema, "SQL schema is required");
        name = normalize(name, "SQL name is required");
    }

    String qualifiedName() {
        return schema + "." + name;
    }

    static SqlName of(String schema, String name) {
        return new SqlName(schema, name);
    }

    private static String normalize(String value, String message) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return normalized;
    }
}

record MetadataInput(UUID id, UUID setId, String sqlSchema, String sqlName) {
    SqlName sqlNameRef() {
        return new SqlName(sqlSchema, sqlName);
    }
}

record ImportOptions(boolean includeRelatedAccessPaths, boolean includeRelatedDerivedRelations) {
    static ImportOptions defaults() {
        return new ImportOptions(true, true);
    }
}

record L0ImportResult(
        L0ImportStatus status,
        ImportBranch branch,
        UUID targetRelationId,
        UUID targetAccessPathId,
        String diagnosticCode,
        String message,
        DiscoveredMetadata discoveredMetadata) {

    static L0ImportResult imported(
            ImportBranch branch,
            UUID targetRelationId,
            UUID targetAccessPathId,
            DiscoveredMetadata discoveredMetadata) {
        return new L0ImportResult(
                L0ImportStatus.IMPORTED,
                branch,
                targetRelationId,
                targetAccessPathId,
                null,
                "Imported metadata",
                discoveredMetadata);
    }

    static L0ImportResult missing(String diagnosticCode, String message) {
        return new L0ImportResult(L0ImportStatus.MISSING, ImportBranch.NON_IMPORTABLE, null, null, diagnosticCode, message, null);
    }

    static L0ImportResult failed(String diagnosticCode, String message) {
        return new L0ImportResult(L0ImportStatus.FAILED, ImportBranch.NON_IMPORTABLE, null, null, diagnosticCode, message, null);
    }
}

record DiscoveredMetadata(
        SqlName relationName,
        String relationKind,
        String sourceKind,
        String nativeType,
        String sqlObjectType,
        String tableType,
        String fingerprint) {}

record ResolvedSqlObject(
        SqlName name,
        String systemSchema,
        String systemName,
        String nativeType,
        String sqlObjectType,
        String tableType,
        SqlName baseRelationName,
        List<SqlName> basedOnRelations,
        int numberKeyFields,
        Boolean uniqueIndex) {

    static ResolvedSqlObject physicalFile(SqlName name) {
        return new ResolvedSqlObject(name, null, null, "PHYSICAL", null, null, null, List.of(), 0, null);
    }

    static ResolvedSqlObject logicalFile(SqlName name, List<SqlName> basedOnRelations, int numberKeyFields) {
        return new ResolvedSqlObject(name, null, null, "LOGICAL", null, null, null, List.copyOf(basedOnRelations), numberKeyFields, null);
    }

    static ResolvedSqlObject index(SqlName name, SqlName baseRelationName, boolean unique) {
        return new ResolvedSqlObject(name, null, null, null, "INDEX", null, baseRelationName, List.of(), 0, unique);
    }

    static ResolvedSqlObject sqlTable(SqlName name) {
        return new ResolvedSqlObject(name, null, null, null, "TABLE", "BASE TABLE", null, List.of(), 0, null);
    }

    static ResolvedSqlObject sqlView(SqlName name) {
        return new ResolvedSqlObject(name, null, null, null, "VIEW", "VIEW", null, List.of(), 0, null);
    }
}

record ColumnMetadata(
        String columnName,
        String systemColumnName,
        int ordinalPosition,
        String sourceSqlTypeName,
        Integer jdbcType,
        Integer length,
        Integer numericPrecision,
        Integer numericScale,
        boolean nullable,
        boolean hidden,
        String columnExpression) {}

record IndexMetadata(
        SqlName providerName,
        String providerSystemSchema,
        SqlName baseRelationName,
        String providerSystemName,
        String providerKind,
        boolean uniqueTuple) {}

record KeyMetadata(
        int ordinalPosition,
        String columnName,
        String systemColumnName,
        String ordering,
        String keyExpression) {}

record DependencyMetadata(SqlName targetName, String dependencyKind) {}
