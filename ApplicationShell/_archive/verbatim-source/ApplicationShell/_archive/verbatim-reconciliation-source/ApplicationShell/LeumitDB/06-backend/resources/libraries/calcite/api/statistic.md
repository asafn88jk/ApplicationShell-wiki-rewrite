---
id: resource-leumitdb-calcite-api-statistic
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/calcite/core/src/main/java/org/apache/calcite/schema/Statistic.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Calcite API: Statistic

## Purpose

Statistic exposes row count, keys, referential constraints, collations, and distribution hints.

## What to keep

- Access paths and manual relationships feed keys/collations/referential constraints.
- Unknown values may remain null, but known metadata should be provided.

## What to drop

- Copying Calcite source into LeumitDB specs.
- Exposing Calcite internals directly to frontend contracts.

## Adapted spec shape

```text
Statistic usage in LeumitDB
  compile metadata snapshot
  create Calcite schema/table/type/statistic objects
  serve through Avatica runtime
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
