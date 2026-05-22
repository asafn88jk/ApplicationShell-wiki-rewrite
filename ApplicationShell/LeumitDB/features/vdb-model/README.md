---
id: feature.leumitdb.vdb-model
aliases:
- feature.leumitdb.vdb-model
kind: feature
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.vdb-save-state.command]]'
- '[[contrib.leumitdb.vdb-compile-snapshot.command]]'
- '[[contrib.leumitdb.vdb-validate-working-state.command]]'
commands:
- '[[commands.ibmi.vdb.saveState]]'
- '[[commands.ibmi.vdb.compileSnapshot]]'
- '[[commands.ibmi.vdb.validateWorkingState]]'
ui:
- '[[ui.leumitdb.virtual-database.overview]]'
- '[[ui.leumitdb.virtual-database.graph]]'
backend:
- '[[backend.leumitdb.vdb-save-state-handler]]'
- '[[backend.leumitdb.vdb-compile-snapshot-handler]]'
- '[[backend.leumitdb.vdb-validate-working-state-handler]]'
- '[[backend.leumitdb.virtual-database-service]]'
- '[[backend.leumitdb.vdb-model-compile-service]]'
dto:
- '[[dto.VirtualDatabaseErrorResponse]]'
- '[[dto.VirtualDatabaseModelRequest]]'
- '[[dto.VirtualSchemaRequest]]'
- '[[dto.VirtualObjectRequest]]'
- '[[dto.VirtualFieldRequest]]'
- '[[dto.VirtualDatabaseSnapshot]]'
- '[[dto.VirtualSchemaSnapshot]]'
- '[[dto.VirtualObjectSnapshot]]'
- '[[dto.VirtualFieldSnapshot]]'
- '[[dto.VdbValidationIssue]]'
- '[[dto.VirtualDatabaseSaveResult]]'
- '[[dto.VirtualDatabaseValidationResult]]'
guardrails:
- '[[guardrail.model-dialect]]'
- '[[guardrail.contract-pack-validation]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/11_sql_ddl_contracts_l0_l1_l2_l3]]'
---

# VDB Model

## Purpose

Keep authored VDB model contracts, snapshots, validation issues, and operation progress model material graph-addressable.

## User flow

Model-dialect JSONC files define source contract intent and are consumed by VDB authoring and compile pages until hardened into schemas or generated contracts.

## Vertical slice

- [[ui.leumitdb.virtual-database.overview]]
- [[ui.leumitdb.virtual-database.graph]]
→ - [[commands.ibmi.vdb.saveState]]
- [[commands.ibmi.vdb.compileSnapshot]]
- [[commands.ibmi.vdb.validateWorkingState]]
→ - [[backend.leumitdb.vdb-save-state-handler]]
- [[backend.leumitdb.vdb-compile-snapshot-handler]]
- [[backend.leumitdb.vdb-validate-working-state-handler]]
- [[backend.leumitdb.virtual-database-service]]
- [[backend.leumitdb.vdb-model-compile-service]]
→ - [[dto.VirtualDatabaseErrorResponse]]
- [[dto.VirtualDatabaseModelRequest]]
- [[dto.VirtualSchemaRequest]]
- [[dto.VirtualObjectRequest]]
- [[dto.VirtualFieldRequest]]
- [[dto.VirtualDatabaseSnapshot]]
- [[dto.VirtualSchemaSnapshot]]
- [[dto.VirtualObjectSnapshot]]
- [[dto.VirtualFieldSnapshot]]
- [[dto.VdbValidationIssue]]
- [[dto.VirtualDatabaseSaveResult]]
- [[dto.VirtualDatabaseValidationResult]]

## Contributions

- [[contrib.leumitdb.vdb-save-state.command]]
- [[contrib.leumitdb.vdb-compile-snapshot.command]]
- [[contrib.leumitdb.vdb-validate-working-state.command]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.vdb-model.commands]]
- [[boundary.leumitdb.vdb-model.ui-surfaces]]
- [[boundary.leumitdb.vdb-model.dto-boundaries]]
- [[boundary.leumitdb.vdb-model.backend-boundaries]]
- [[boundary.leumitdb.vdb-model.validation]]
- [[boundary.leumitdb.vdb-model.guardrails]]
- [[boundary.leumitdb.vdb-model.generated-artifacts]]

## Implementation links

- `backend/src/main/java/com/leumitdb/vdb/VirtualDatabaseService.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/CompileVirtualDatabaseCommandHandler.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/SaveVirtualDatabaseModelCommandHandler.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/ValidateVirtualDatabaseCommandHandler.java`
- `contracts/virtual-db-model/models/authored-virtual-database.model.jsonc`

## Guardrails

- [[guardrail.model-dialect]]
- [[guardrail.contract-pack-validation]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]
- [[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/11_sql_ddl_contracts_l0_l1_l2_l3]]
