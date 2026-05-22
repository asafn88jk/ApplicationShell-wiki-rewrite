---
id: contrib.leumitdb.connections.api-adapter
kind: contribution
contributionType: api-adapter
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.api-adapter]]'
feature: '[[feature.leumitdb.connection-profiles]]'
dto:
- '[[dto.ConnectionProfileView]]'
- '[[dto.ConnectionCheckResult]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]]'
---

# Connections API Adapter

## Purpose

Adapts generated LeumitDB API DTOs to the [[feature.leumitdb.connection-profiles]] frontend API boundary.

## DTOs

- [[dto.ConnectionProfileView]]
- [[dto.ConnectionCheckResult]]

## Implementation links

- `frontend/src/clients/leumitdb/api/connectionProfiles.ts`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.frontend-api-adapter-exceptions]]
