---
id: resource-leumitdb-calcite-api-table
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/calcite/core/src/main/java/org/apache/calcite/schema/Table.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Calcite API: Table

## Purpose

Table exposes row type, statistics, and JDBC table type.

## What to keep

- Each L0/L1/L2 relation projection becomes a Calcite Table implementation.
- Row type must be built from SQL-visible metadata through RelDataTypeFactory.

## What to drop

- Copying Calcite source into LeumitDB specs.
- Exposing Calcite internals directly to frontend contracts.

## Adapted spec shape

```text
Table usage in LeumitDB
  compile metadata snapshot
  create Calcite schema/table/type/statistic objects
  serve through Avatica runtime
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
