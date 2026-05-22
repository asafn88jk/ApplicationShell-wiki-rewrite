---
id: resource-leumitdb-l0-type-mapping-caveats
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/08-data-type-mapping-caveats.md
relatedSpecs:
- ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# IBM i SQL-visible Type Mapping Caveats

## Purpose

Curate type mapping rules for SQL-visible metadata into Calcite-facing types.

## What to keep

- Use SQL-visible type metadata from QSYS2/JDBC as the public model.
- Keep DDS-only type codes out of public DTOs.
- Large objects map to string/binary-compatible Calcite types with a large-object marker.
- DECIMAL/NUMERIC keep precision and scale.
- Date/time/timestamp map to Calcite date/time/timestamp families.

## What to drop

- Old DDS-only mapping as the public model.
- Silent fallback without diagnostics for unknown types.

## Adapted spec shape

```text
L0Column type fields
  sourceSqlTypeName
  jdbcType
  calciteTypeName
  precision / scale / length
  nullable
  largeObject
```

## Use in specs

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
