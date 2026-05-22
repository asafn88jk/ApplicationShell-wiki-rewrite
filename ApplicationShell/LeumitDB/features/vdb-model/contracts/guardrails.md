---
owner: LeumitDB
kind: domain
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.vdb-model]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/11_sql_ddl_contracts_l0_l1_l2_l3]]'
id: boundary.leumitdb.vdb-model.guardrails
aliases:
- boundary.leumitdb.vdb-model.guardrails
links: &id001
- '[[guardrail.model-dialect]]'
- '[[guardrail.contract-pack-validation]]'
guardrails: *id001
---

# Guardrails

## Purpose

Deterministic proof commands and static checks relevant to this feature.

## Feature

- [[feature.leumitdb.vdb-model]]

## Linked graph nodes

- [[guardrail.model-dialect]]
- [[guardrail.contract-pack-validation]]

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
