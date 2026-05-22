---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.l0-import]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/03-qsys2-import-strategy]]'
id: boundary.leumitdb.l0-import.validation
aliases:
- boundary.leumitdb.l0-import.validation
links:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
- '[[slot.semantic-shell.semantic-validation]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
---

# Validation and Security

## Purpose

Validation, semantic checks, permissions, and failure boundaries for this feature.

## Feature

- [[feature.leumitdb.l0-import]]

## Linked graph nodes

- [[guardrail.contract-pack-validation]]
- [[guardrail.semantic-shell-static-guard]]
- [[guardrail.backend-maven-tests]]
- [[slot.semantic-shell.semantic-validation]]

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
