---
id: contrib.leumitdb.users.api-adapter
kind: contribution
contributionType: api-adapter
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.api-adapter]]'
feature: '[[feature.leumitdb.user-admin-bridge]]'
dto:
- '[[dto.UserView]]'
- '[[dto.CreateUserRequest]]'
- '[[dto.UpdateUserRequest]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]]'
---

# Users API Adapter

## Purpose

Adapts generated LeumitDB API DTOs to the [[feature.leumitdb.user-admin-bridge]] frontend API boundary.

## DTOs

- [[dto.UserView]]
- [[dto.CreateUserRequest]]
- [[dto.UpdateUserRequest]]

## Implementation links

- `frontend/src/clients/leumitdb/api/users.ts`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.frontend-api-adapter-exceptions]]
