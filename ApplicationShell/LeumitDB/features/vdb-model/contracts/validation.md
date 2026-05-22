---
owner: LeumitDB
kind: domain
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.vdb-model]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/11_sql_ddl_contracts_l0_l1_l2_l3]]'
id: boundary.leumitdb.vdb-model.validation
aliases:
- boundary.leumitdb.vdb-model.validation
links:
- '[[guardrail.model-dialect]]'
- '[[guardrail.contract-pack-validation]]'
- '[[slot.semantic-shell.semantic-validation]]'
guardrails:
- '[[guardrail.model-dialect]]'
- '[[guardrail.contract-pack-validation]]'
---

# Validation and Security

## Purpose

Validation, semantic checks, permissions, and failure boundaries for this feature.

## Feature

- [[feature.leumitdb.vdb-model]]

## Linked graph nodes

- [[guardrail.model-dialect]]
- [[guardrail.contract-pack-validation]]
- [[slot.semantic-shell.semantic-validation]]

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
