---
id: resource-leumitdb-calcite-relationship-overlay-mapping
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/calcite-avatica-afsql-implementation-pack/08_relationship_overlay_to_calcite_and_jdbc_metadata.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Relationships to Calcite and JDBC Metadata

## Purpose

Curate how manual relationships become planner statistics and Avatica metadata.

## What to keep

- Manual relationships are modeled separately from refreshable IBM i metadata.
- Calcite Statistic exposes referential constraints for planner use.
- Avatica metadata methods expose imported/exported/cross-reference key rows to JDBC clients.
- Overlay validation must reject missing tables, missing columns, and incompatible column pairs.

## What to drop

- Making relationships part of the IBM i refresh payload.
- Assuming Calcite planner statistics alone satisfy JDBC client metadata.

## Adapted spec shape

```text
manual FK relationship
  child relation/columns
  parent relation/columns
  cardinality and name
  validation issues
  -> Statistic referential constraint
  -> Avatica Meta FK rows
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
