---
id: resource-leumitdb-calcite-query-runtime-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping.md
- ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/calcite-query-router.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/**
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/calcite/runtime/**
implementationDeps: []
testingDeps: []
---
# Calcite Query Runtime Guide

## Purpose

Guide implementation of [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec]] from local curated resources.

## Inputs

- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design]]
- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping]]
- [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/calcite-query-router]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table]]
- [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic]]

## Combined rule/model

```text
Avatica/management query
  -> resolve LeumitDB user
  -> resolve selected connection profile
  -> open JT400 JDBC as needed
  -> execute through Calcite table scan/runtime adapter
  -> return rows or JDBC metadata
```

## Implementation notes

- Runtime connection is per user and selected by profile name.
- Compiled model must not store IBM i username/password.
- Query routing is backend-only and reports diagnostics through result/operation contracts.

## Testing notes

- Use a published virtual database and saved connection profile.
- Verify execution and metadata calls separately.

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec]]

## Open gaps

- Fill exact code and fixture data during the implementation packet pass.

## Lane E cold packet additions

- Runtime context is created from authenticated Avatica user plus URL path: `virtualDatabaseId` and `connectionProfileName`.
- Table scans resolve the IBM i profile at query time through owner-scoped profile lookup.
- Use [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql]] for the no-mock Avatica smoke path.
