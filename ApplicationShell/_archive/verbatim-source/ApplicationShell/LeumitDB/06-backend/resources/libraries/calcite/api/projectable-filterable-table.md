---
id: resource-leumitdb-calcite-api-projectable-filterable-table
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/calcite/core/src/main/java/org/apache/calcite/schema/ProjectableFilterableTable.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Calcite API: ProjectableFilterableTable

## Purpose

ProjectableFilterableTable scans rows with optional filters and projected columns.

## What to keep

- Initial runtime can implement projection pushdown and selectively accept filters.
- Rejected filters stay for Calcite to apply above the table scan.

## What to drop

- Copying Calcite source into LeumitDB specs.
- Exposing Calcite internals directly to frontend contracts.

## Adapted spec shape

```text
ProjectableFilterableTable usage in LeumitDB
  compile metadata snapshot
  create Calcite schema/table/type/statistic objects
  serve through Avatica runtime
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
