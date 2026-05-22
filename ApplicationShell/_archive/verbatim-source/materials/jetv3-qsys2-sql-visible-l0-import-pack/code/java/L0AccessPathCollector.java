package com.jet.v3.ibmi.calcite.l0.importer;

import java.util.ArrayList;
import java.util.List;

public final class L0AccessPathCollector {
    private final Qsys2Client qsys2;

    public L0AccessPathCollector(Qsys2Client qsys2) {
        this.qsys2 = qsys2;
    }

    public List<L0MetadataImportService.L0AccessPath> collectForBaseRelation(
            L0MetadataImportService.L0Relation relation
    ) {
        List<IndexRow> indexes = qsys2.findSqlIndexesForBaseRelation(relation.id());
        List<L0MetadataImportService.L0AccessPath> result = new ArrayList<>();

        for (IndexRow index : indexes) {
            List<KeyRow> keys = qsys2.findIndexKeys(index.indexSchema(), index.indexName());
            result.add(toAccessPath(index, keys));
        }

        return result;
    }

    public L0MetadataImportService.L0AccessPath collectDirectProvider(ClassifiedRelation provider) {
        IndexRow index = qsys2.findIndexByName(provider.sqlName());
        List<KeyRow> keys = qsys2.findIndexKeys(index.indexSchema(), index.indexName());
        return toAccessPath(index, keys);
    }

    private L0MetadataImportService.L0AccessPath toAccessPath(IndexRow index, List<KeyRow> keys) {
        // Map SYSINDEXES + ordered SYSKEYS rows into L0AccessPath.
        // Derive usable prefixes from ordered key tuple.
        // Set selectSubstitutionAllowed to false.
        return new L0MetadataImportService.L0AccessPath();
    }

    public interface Qsys2Client {
        List<IndexRow> findSqlIndexesForBaseRelation(String relationId);
        IndexRow findIndexByName(L0MetadataImportService.SqlName sqlName);
        List<KeyRow> findIndexKeys(String indexSchema, String indexName);
    }

    public record IndexRow(
            String indexSchema,
            String indexName,
            String tableSchema,
            String tableName,
            boolean unique
    ) {}

    public record KeyRow(
            int ordinalPosition,
            String columnName,
            String ordering,
            String keyExpression
    ) {}
}
