---
id: resource-leumitdb-calcite-namespace-mapping
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/calcite-avatica-afsql-implementation-pack/05_namespace_mapping_strategy.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Calcite Namespace Mapping Strategy

## Purpose

Curate catalog/schema/table naming for the LeumitDB virtual database runtime.

## What to keep

- Virtual database/context ID maps to JDBC/Calcite catalog.
- Schemas represent RAW, L1, L2, and system namespaces.
- Tables expose SQL-safe virtual names while retaining source object references in metadata.
- Area/schema namespaces are one-level UI/graph grouping containers.

## What to drop

- Using IBM i system name or library as the only catalog concept.
- Leaking internal saved IDs into JDBC-visible table names.

## Adapted spec shape

```text
catalog = virtual database id
schema  = RAW_<library> | L1_<area> | L2_<area> | SYS
table   = SQL-safe table/projection name
column  = SQL-safe column name
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
