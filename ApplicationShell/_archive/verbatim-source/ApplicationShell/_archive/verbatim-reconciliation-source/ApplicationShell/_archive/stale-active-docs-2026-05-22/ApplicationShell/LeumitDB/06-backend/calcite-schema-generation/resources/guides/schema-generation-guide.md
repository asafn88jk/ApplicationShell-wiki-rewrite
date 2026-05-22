---
id: resource-leumitdb-calcite-schema-generation-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/namespace-mapping.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc.md
- ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/**
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/calcite/schema/**
implementationDeps: []
testingDeps: []
---
# Calcite Schema Generation Guide

## Purpose

Guide implementation of [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec]] from local curated resources.

## Inputs

- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/namespace-mapping]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc]]
- [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name]]

## Combined rule/model

```text
published virtual database
  -> Calcite catalog id
  -> RAW/L1/L2 schemas
  -> Table implementations from compiled relation metadata
  -> row types from SQL-visible type mapping
  -> Statistic keys/FKs/collations from access paths and relationships
```

## Mermaid process pointer

The exact L0-to-Calcite compile and runtime diagrams live in [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md#Mermaid L0 to Calcite schema mapping process]].

## Implementation notes

- Compile from saved virtual database state, not UI projection state.
- Manual relationships are compiled separately from refreshable IBM i metadata.
- Use SQL-safe names while retaining source object references in metadata.

## Testing notes

- Compile fixture should include table/view, access-path tuple, and manual FK relationship.
- Verify row types and Statistic metadata through Calcite APIs.

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec]]

## Open gaps

- Fill exact code and fixture data during the implementation packet pass.

## Lane E cold packet additions

- Implement `VirtualDatabaseCompiler` first, then wire Calcite `SchemaFactory`/`Schema` classes against the compiled artifact.
- Treat `ProjectableFilterableTable` as the source-backed scan seam; do not hide runtime IBM i credentials in schema operands.
- Use the compiled model fixture in [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json]] as the minimum output shape.
