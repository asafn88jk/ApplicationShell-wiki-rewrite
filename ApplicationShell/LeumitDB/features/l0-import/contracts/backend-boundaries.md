---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.l0-import]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/03-qsys2-import-strategy]]'
id: boundary.leumitdb.l0-import.backend-boundaries
aliases:
- boundary.leumitdb.l0-import.backend-boundaries
links:
- '[[backend.leumitdb.metadata-import-handler]]'
- '[[backend.leumitdb.l0-metadata-import-service]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.l0-import]]

## Linked graph nodes

- [[backend.leumitdb.metadata-import-handler]]
- [[backend.leumitdb.l0-metadata-import-service]]

## Implementation links

- `backend/src/main/java/com/leumitdb/catalog/commands/ImportMetadataSetCommandHandler.java`
- `backend/src/main/java/com/leumitdb/ibmi/metadata/L0MetadataImportService.java`
- `contracts/l0-import/schemas/l0-import-result.schema.json`

## Guardrails

- [[guardrail.contract-pack-validation]]
- [[guardrail.semantic-shell-static-guard]]
- [[guardrail.backend-maven-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]
- [[_archive/verbatim-source/materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/03-qsys2-import-strategy]]
