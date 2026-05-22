---
id: resource-leumitdb-calcite-api-sql-type-name
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/calcite/core/src/main/java/org/apache/calcite/sql/type/SqlTypeName.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Calcite API: SqlTypeName

## Purpose

SqlTypeName is the Calcite enum for SQL type construction.

## What to keep

- LeumitDB type mapping chooses these names from SQL-visible/JDBC metadata.
- Unknown or unsupported mappings must surface diagnostics.

## What to drop

- Copying Calcite source into LeumitDB specs.
- Exposing Calcite internals directly to frontend contracts.

## Adapted spec shape

```text
SqlTypeName usage in LeumitDB
  compile metadata snapshot
  create Calcite schema/table/type/statistic objects
  serve through Avatica runtime
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
