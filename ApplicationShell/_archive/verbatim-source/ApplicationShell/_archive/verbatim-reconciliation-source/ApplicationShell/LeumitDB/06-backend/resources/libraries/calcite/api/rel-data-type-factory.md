---
id: resource-leumitdb-calcite-api-rel-data-type-factory
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/calcite/core/src/main/java/org/apache/calcite/rel/type/RelDataTypeFactory.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Calcite API: RelDataTypeFactory

## Purpose

RelDataTypeFactory builds canonical Calcite type descriptors.

## What to keep

- Type mapper uses it to create SQL types, nullable types, and struct row types.
- All row types should come through the supplied factory.

## What to drop

- Copying Calcite source into LeumitDB specs.
- Exposing Calcite internals directly to frontend contracts.

## Adapted spec shape

```text
RelDataTypeFactory usage in LeumitDB
  compile metadata snapshot
  create Calcite schema/table/type/statistic objects
  serve through Avatica runtime
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
