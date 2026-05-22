---
owner: LeumitDB
kind: domain
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.vdb-model]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/11_sql_ddl_contracts_l0_l1_l2_l3]]'
id: boundary.leumitdb.vdb-model.ui-surfaces
aliases:
- boundary.leumitdb.vdb-model.ui-surfaces
links:
- '[[ui.leumitdb.virtual-database.overview]]'
- '[[ui.leumitdb.virtual-database.graph]]'
guardrails:
- '[[guardrail.model-dialect]]'
- '[[guardrail.contract-pack-validation]]'
---

# UI Surfaces

## Purpose

UI surfaces and shell-hosted interaction surfaces consumed by this feature.

## Feature

- [[feature.leumitdb.vdb-model]]

## Linked graph nodes

- [[ui.leumitdb.virtual-database.overview]]
- [[ui.leumitdb.virtual-database.graph]]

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
