---
id: contrib.leumitdb.virtual-databases.api-adapter
kind: contribution
contributionType: api-adapter
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.api-adapter]]'
feature: '[[feature.leumitdb.virtual-databases]]'
dto:
- '[[dto.VirtualDatabaseSnapshot]]'
- '[[dto.VirtualDatabaseSaveResult]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]]'
---

# Virtual Databases API Adapter

## Purpose

Adapts generated LeumitDB API DTOs to the [[feature.leumitdb.virtual-databases]] frontend API boundary.

## DTOs

- [[dto.VirtualDatabaseSnapshot]]
- [[dto.VirtualDatabaseSaveResult]]

## Implementation links

- `frontend/src/clients/leumitdb/api/virtualDatabases.ts`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.frontend-api-adapter-exceptions]]
