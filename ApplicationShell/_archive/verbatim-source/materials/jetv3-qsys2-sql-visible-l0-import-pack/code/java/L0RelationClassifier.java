package com.jet.v3.ibmi.calcite.l0.importer;

import java.util.List;

public final class L0RelationClassifier {
    private final Qsys2Client qsys2;

    public L0RelationClassifier(Qsys2Client qsys2) {
        this.qsys2 = qsys2;
    }

    public ClassifiedRelation classify(L0MetadataImportService.SqlName target) {
        SysFileRow row = qsys2.resolve(target);

        if (row == null) {
            return ClassifiedRelation.nonImportable(target, "NOT_FOUND");
        }

        if ("INDEX".equalsIgnoreCase(row.sqlObjectType())) {
            return ClassifiedRelation.accessPathProvider(target);
        }

        if ("TABLE".equalsIgnoreCase(row.sqlObjectType()) || isSqlVisibleBase(row)) {
            return ClassifiedRelation.baseRelation(target);
        }

        if ("VIEW".equalsIgnoreCase(row.sqlObjectType()) || isSqlVisibleDerived(row)) {
            return ClassifiedRelation.derivedRelation(target);
        }

        return ClassifiedRelation.nonImportable(target, "UNCLASSIFIED");
    }

    private boolean isSqlVisibleBase(SysFileRow row) {
        return "PHYSICAL".equalsIgnoreCase(row.nativeType()) && row.sqlObjectType() == null;
    }

    private boolean isSqlVisibleDerived(SysFileRow row) {
        return "LOGICAL".equalsIgnoreCase(row.nativeType()) && row.sqlObjectType() == null;
    }

    public L0MetadataImportService.L0Relation loadRelation(
            ClassifiedRelation classified,
            CalciteTypeMapper typeMapper
    ) {
        List<ColumnRow> columns = qsys2.columns(classified.sqlName());
        // Build L0Relation and map ColumnRow -> L0Column with typeMapper.
        return new L0MetadataImportService.L0Relation();
    }

    public List<L0MetadataImportService.L0Constraint> loadConstraints(String relationId) {
        return qsys2.constraints(relationId);
    }

    public List<L0MetadataImportService.SqlName> loadDependencyTargets(String relationId) {
        return qsys2.dependencies(relationId);
    }

    public L0MetadataImportService.SqlName resolveAccessPathBaseRelation(ClassifiedRelation classified) {
        return qsys2.baseRelationForIndex(classified.sqlName());
    }

    public interface Qsys2Client {
        SysFileRow resolve(L0MetadataImportService.SqlName target);
        List<ColumnRow> columns(L0MetadataImportService.SqlName target);
        List<L0MetadataImportService.L0Constraint> constraints(String relationId);
        List<L0MetadataImportService.SqlName> dependencies(String relationId);
        L0MetadataImportService.SqlName baseRelationForIndex(L0MetadataImportService.SqlName indexName);
    }

    public record SysFileRow(
            String tableSchema,
            String tableName,
            String systemTableSchema,
            String systemTableName,
            String nativeType,
            String sqlObjectType
    ) {}

    public record ColumnRow(
            String columnName,
            int ordinalPosition,
            String dataType,
            Integer jdbcType,
            Integer length,
            Integer precision,
            Integer scale,
            boolean nullable
    ) {}
}

enum ClassifiedRelationKind {
    BASE_RELATION,
    DERIVED_RELATION,
    ACCESS_PATH_PROVIDER,
    NON_IMPORTABLE
}

record ClassifiedRelation(
        ClassifiedRelationKind kind,
        L0MetadataImportService.SqlName sqlName,
        String reason
) {
    static ClassifiedRelation baseRelation(L0MetadataImportService.SqlName sqlName) {
        return new ClassifiedRelation(ClassifiedRelationKind.BASE_RELATION, sqlName, null);
    }

    static ClassifiedRelation derivedRelation(L0MetadataImportService.SqlName sqlName) {
        return new ClassifiedRelation(ClassifiedRelationKind.DERIVED_RELATION, sqlName, null);
    }

    static ClassifiedRelation accessPathProvider(L0MetadataImportService.SqlName sqlName) {
        return new ClassifiedRelation(ClassifiedRelationKind.ACCESS_PATH_PROVIDER, sqlName, null);
    }

    static ClassifiedRelation nonImportable(L0MetadataImportService.SqlName sqlName, String reason) {
        return new ClassifiedRelation(ClassifiedRelationKind.NON_IMPORTABLE, sqlName, reason);
    }
}
