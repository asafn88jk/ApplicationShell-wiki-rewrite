---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.l0-import]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/03-qsys2-import-strategy]]'
id: boundary.leumitdb.l0-import.ui-surfaces
aliases:
- boundary.leumitdb.l0-import.ui-surfaces
links:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
---

# UI Surfaces

## Purpose

UI surfaces and shell-hosted interaction surfaces consumed by this feature.

## Feature

- [[feature.leumitdb.l0-import]]

## Linked graph nodes

- [[ui.leumitdb.metadata-catalog.create-editor]]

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
