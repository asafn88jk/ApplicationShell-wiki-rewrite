---
id: feature.leumitdb.l0-import
aliases:
- feature.leumitdb.l0-import
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.metadata-import.command]]'
commands:
- '[[commands.ibmi.metadata.import]]'
ui:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
backend:
- '[[backend.leumitdb.metadata-import-handler]]'
- '[[backend.leumitdb.l0-metadata-import-service]]'
dto:
- '[[dto.MetadataSetInputRequest]]'
- '[[dto.MetadataSetInputView]]'
- '[[dto.MetadataSetMemberView]]'
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
codegen: []
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/materials/jetv3-qsys2-sql-visible-l0-import-pack/docs/03-qsys2-import-strategy]]'
---

# L0 Import

## Purpose

Import SQL-visible IBM i metadata into a normalized L0 boundary without leaking native DDS/JT400 fields into public DTOs.

## User flow

A metadata import scope selects explicit relation inputs, runs QSYS2/JDBC-backed import, validates schema fixtures, and yields L0 relation/column/access-path facts.

## Vertical slice

- [[ui.leumitdb.metadata-catalog.create-editor]]
→ - [[commands.ibmi.metadata.import]]
→ - [[backend.leumitdb.metadata-import-handler]]
- [[backend.leumitdb.l0-metadata-import-service]]
→ - [[dto.MetadataSetInputRequest]]
- [[dto.MetadataSetInputView]]
- [[dto.MetadataSetMemberView]]
- [[dto.MetadataSetView]]
- [[dto.MetadataImportResponse]]

## Contributions

- [[contrib.leumitdb.metadata-import.command]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.l0-import.commands]]
- [[boundary.leumitdb.l0-import.ui-surfaces]]
- [[boundary.leumitdb.l0-import.dto-boundaries]]
- [[boundary.leumitdb.l0-import.backend-boundaries]]
- [[boundary.leumitdb.l0-import.validation]]
- [[boundary.leumitdb.l0-import.guardrails]]
- [[boundary.leumitdb.l0-import.generated-artifacts]]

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
