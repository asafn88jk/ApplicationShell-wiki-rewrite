---
id: resource-leumitdb-l0-relation-classifier
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: spec-local
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/code/java/L0RelationClassifier.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0RelationClassifier.java
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/L0RelationClassifierTest.java
implementationDeps: []
testingDeps: []
---

# L0RelationClassifier Java Skeleton

## Purpose

Curate object classification for `LIB.FILE` metadata import. Classification uses QSYS2/JDBC evidence, not UI assumptions.

## What to keep

- Classifier returns `BASE_RELATION`, `DERIVED_RELATION`, `ACCESS_PATH_PROVIDER`, or `NON_IMPORTABLE`.
- `SYSFILES` is first evidence, `SYSTABLES` cross-checks relation shape, `SYSINDEXES` resolves direct SQL indexes, and JDBC is fallback.
- Diagnostics explain ambiguous or unsupported objects.

## What to drop

- Treating displayable IX/LF evidence as editable explorer inputs.
- Hard-coding object types without diagnostics.
- Creating relation rows for IX/index objects.

## Adapted enum and records

```java
package com.leumitdb.catalog.l0;

public enum ClassifiedRelationKind {
    BASE_RELATION,
    DERIVED_RELATION,
    ACCESS_PATH_PROVIDER,
    NON_IMPORTABLE
}

public record ClassifiedRelation(
        ClassifiedRelationKind kind,
        SqlName requestedName,
        SqlName resolvedName,
        SourceKind sourceKind,
        ResolvedSqlObject evidence,
        List<DiagnosticDraft> diagnostics
) {}

public enum SourceKind {
    DDS_PF,
    DDS_LF,
    DDS_JLF,
    DDS_IX,
    SQL_TABLE,
    SQL_VIEW,
    SQL_INDEX,
    UNKNOWN
}
```

## Classification algorithm

```java
public ClassifiedRelation classify(Connection connection, SqlName requested) throws SQLException {
    Optional<ResolvedSqlObject> resolved = qsys2.resolveTarget(connection, requested);
    if (resolved.isEmpty()) {
        return nonImportable(requested, "TARGET_NOT_FOUND");
    }

    ResolvedSqlObject r = resolved.get();

    if (r.sqlObjectTypeIs("INDEX") || qsys2.loadSqlIndexByName(connection, r.sqlName()).isPresent()) {
        return accessPathProvider(r, SourceKind.SQL_INDEX);
    }

    if (r.sqlObjectTypeIs("TABLE") || r.systablesTableLike()) {
        return base(r, r.nativePhysical() ? SourceKind.DDS_PF : SourceKind.SQL_TABLE);
    }

    if (r.sqlObjectTypeIs("VIEW") || r.systablesViewLike()) {
        return derived(r, r.nativeLogical() ? classifyLogicalSource(r) : SourceKind.SQL_VIEW);
    }

    if (r.nativePhysical() && r.selectableColumnsObserved()) {
        return base(r, SourceKind.DDS_PF);
    }

    if (r.nativeLogical()) {
        if (r.indexLikeWithBaseAndKeyEvidence()) {
            return accessPathProvider(r, SourceKind.DDS_IX);
        }
        return derived(r, classifyLogicalSource(r));
    }

    return nonImportable(requested, "TARGET_AMBIGUOUS");
}
```

## Logical source split

```java
private SourceKind classifyLogicalSource(ResolvedSqlObject r) {
    if (r.basedOnFileCount().orElse(0) > 1) {
        return SourceKind.DDS_JLF;
    }
    return SourceKind.DDS_LF;
}
```

If `basedOnFileCount` is unavailable for a logical file, classify it as `DDS_LF` only when dependency evidence yields one base. Otherwise classify as `DERIVED_RELATION` with `SourceKind.UNKNOWN` plus `LOGICAL_FILE_BASES_UNKNOWN` diagnostic.

## Relationship to persistence

- `BASE_RELATION` and `DERIVED_RELATION` are persisted in `l0_relation`.
- `ACCESS_PATH_PROVIDER` is persisted in `l0_access_path` after resolving/importing its base.
- `NON_IMPORTABLE` is persisted only as input status/diagnostic.

## Required diagnostics

| Code | Classifier condition |
|---|---|
| `TARGET_NOT_FOUND` | no QSYS2/JDBC evidence |
| `TARGET_AMBIGUOUS` | conflicting object shape evidence |
| `LOGICAL_FILE_BASES_UNKNOWN` | logical file without reliable based-on/dependency evidence |
| `DDS_IX_UNSUPPORTED` | IX-like object without base+key evidence |
| `SOURCE_FILE_NON_IMPORTABLE` | source file or non-selectable object |

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
