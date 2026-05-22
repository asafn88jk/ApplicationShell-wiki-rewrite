---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.user-admin-bridge]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]'
id: boundary.leumitdb.user-admin-bridge.backend-boundaries
aliases:
- boundary.leumitdb.user-admin-bridge.backend-boundaries
links:
- '[[backend.leumitdb.self-user-controller]]'
- '[[backend.leumitdb.admin-user-controller]]'
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.user-admin-bridge]]

## Linked graph nodes

- [[backend.leumitdb.self-user-controller]]
- [[backend.leumitdb.admin-user-controller]]

## Implementation links

- `backend/src/main/java/com/leumitdb/access/AdminUserController.java`
- `backend/src/main/java/com/leumitdb/access/SelfUserController.java`
- `frontend/src/clients/leumitdb/api/auth.ts`
- `frontend/src/clients/leumitdb/api/users.ts`
- `frontend/src/clients/leumitdb/app/LoginScreen.tsx`
- `frontend/src/shell/auth/LoginSurfaceHost.tsx`
- `frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.frontend-api-adapter-exceptions]]
- [[guardrail.backend-maven-tests]]
- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]
- [[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]
