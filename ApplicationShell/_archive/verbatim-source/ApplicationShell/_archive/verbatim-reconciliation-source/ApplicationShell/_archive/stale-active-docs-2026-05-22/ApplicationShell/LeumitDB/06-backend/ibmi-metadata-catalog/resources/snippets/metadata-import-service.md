---
id: resource-leumitdb-l0-metadata-import-service
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: spec-local
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/code/java/L0MetadataImportService.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0MetadataImportService.java
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/L0MetadataImportServiceTest.java
implementationDeps: []
testingDeps: []
---

# L0MetadataImportService Java Skeleton

## Purpose

Curate importer orchestration for LeumitDB. This is adapted from the JETv3 material and must be implemented with LeumitDB repositories, transaction boundaries, and active connection handling from the surrounding catalog service.

## What to keep

- Importer takes a SQL name and import context/options.
- Classifier decides the branch from QSYS2/JDBC evidence.
- Visited set prevents cycles and records `IMPORT_RECURSION_GUARD` diagnostics.
- Base relation branch imports columns, formal constraints, and access paths.
- Derived relation branch imports columns and dependency edges, then recursively imports bases.
- Access-path provider branch resolves/imports the base relation before attaching key tuple data.

## What to drop

- Package names and DTO names from material as final LeumitDB code.
- Any branch that creates duplicate objects per metadata set.
- Any direct connection profile lookup in `L0MetadataImportService`; the caller passes the active `Connection`.

## Adapted implementation shape

```java
package com.leumitdb.catalog.l0;

public final class L0MetadataImportService {
    private final L0RelationClassifier classifier;
    private final L0AccessPathCollector accessPaths;
    private final L0RelationRepository relations;
    private final L0ColumnRepository columns;
    private final L0ConstraintRepository constraints;
    private final L0DependencyRepository dependencies;
    private final L0DiagnosticRepository diagnostics;
    private final MetadataSetMembershipRepository memberships;
    private final MetadataSetInputRepository inputs;

    public L0ImportResult importSqlName(Connection connection, SqlName target, ImportContext context) throws SQLException {
        return importSqlName(connection, target, context, new ImportVisitSet());
    }

    private L0ImportResult importSqlName(
            Connection connection,
            SqlName target,
            ImportContext context,
            ImportVisitSet visited
    ) throws SQLException {
        ClassifiedRelation classified = classifier.classify(connection, target);
        VisitKey key = VisitKey.from(classified);
        if (!visited.add(key)) {
            diagnostics.add(DiagnosticDraft.info("IMPORT_RECURSION_GUARD", target));
            return L0ImportResult.guard(target);
        }

        return switch (classified.kind()) {
            case BASE_RELATION -> importBaseRelation(connection, classified, context, visited);
            case DERIVED_RELATION -> importDerivedRelation(connection, classified, context, visited);
            case ACCESS_PATH_PROVIDER -> importAccessPathProvider(connection, classified, context, visited);
            case NON_IMPORTABLE -> recordNonImportable(classified, context);
        };
    }
}
```

## Branch persistence rules

```java
private L0ImportResult importBaseRelation(...) {
    L0Relation relation = relations.upsertResolvedRelation(classified.resolved(), BASE, generation, now);
    columns.replaceColumns(relation.id(), classifier.loadColumns(...), generation);
    constraints.replaceConstraints(relation.id(), classifier.loadFormalConstraints(...), generation);
    for (AccessPathDraft path : accessPaths.collectForBaseRelation(connection, relation)) {
        L0AccessPath saved = accessPathRepository.upsertAccessPath(relation.id(), path, generation);
        accessPathRepository.replaceKeyParts(saved.id(), path.keyParts());
    }
    memberships.ensureGlobalRelationMember(relation.id());
    memberships.ensureNamedRelationMember(context.setId(), relation.id(), context.inputId());
    inputs.markImported(context.inputId(), relation.id(), null, now);
    return L0ImportResult.importedRelation(relation.id());
}
```

```java
private L0ImportResult importAccessPathProvider(...) {
    SqlName baseName = classifier.resolveAccessPathBaseRelation(connection, classified);
    L0ImportResult base = importSqlName(connection, baseName, context.asRelatedImport(), visited);
    AccessPathDraft draft = accessPaths.collectDirectProvider(connection, classified, base.requireRelationId());
    L0AccessPath saved = accessPathRepository.upsertAccessPath(base.requireRelationId(), draft, generation);
    accessPathRepository.replaceKeyParts(saved.id(), draft.keyParts());
    memberships.ensureNamedAccessPathReference(context.setId(), base.requireRelationId(), saved.id(), context.inputId());
    inputs.markImported(context.inputId(), base.requireRelationId(), saved.id(), now);
    return L0ImportResult.importedAccessPath(base.requireRelationId(), saved.id());
}
```

## Required test cases

- Base relation writes one relation and replaces columns/constraints/access paths.
- Derived relation imports base dependencies once with a visited guard.
- Direct SQL index import points the input row to base relation + access path.
- DDS IX without key evidence records `DDS_IX_UNSUPPORTED` and no IX relation.
- Named set import into two sets yields one global relation id.

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
