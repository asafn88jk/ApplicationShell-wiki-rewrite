---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.connection-profiles]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
id: boundary.leumitdb.connection-profiles.dto-boundaries
aliases:
- boundary.leumitdb.connection-profiles.dto-boundaries
links:
- '[[dto.ConnectionProfileView]]'
- '[[dto.ActiveRuntimeConnectionView]]'
- '[[dto.ConnectionCheckStatus]]'
- '[[dto.ConnectionCheckAction]]'
- '[[dto.ConnectionCheckStep]]'
- '[[dto.ConnectionCheckLogEntry]]'
- '[[dto.ConnectionCheckResult]]'
- '[[dto.ConnectionTestResult]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# DTO Boundaries

## Purpose

DTOs crossing generated frontend API, backend API, and command result boundaries.

## Feature

- [[feature.leumitdb.connection-profiles]]

## Linked graph nodes

- [[dto.ConnectionProfileView]]
- [[dto.ActiveRuntimeConnectionView]]
- [[dto.ConnectionCheckStatus]]
- [[dto.ConnectionCheckAction]]
- [[dto.ConnectionCheckStep]]
- [[dto.ConnectionCheckLogEntry]]
- [[dto.ConnectionCheckResult]]
- [[dto.ConnectionTestResult]]

## Implementation links

- `backend/src/main/java/com/leumitdb/ibmi/profile/ConnectionProfileController.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/RuntimeConnectionController.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/commands/TestConnectionProfileCommandHandler.java`
- `frontend/src/clients/leumitdb/api/connectionProfiles.ts`
- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.generated-contracts-fresh]]
- [[guardrail.backend-maven-tests]]
- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]
