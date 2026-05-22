---
id: feature.leumitdb.user-admin-bridge
aliases:
- feature.leumitdb.user-admin-bridge
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.user-management.bridge]]'
- '[[contrib.leumitdb.login-surface.editor-surface]]'
- '[[contrib.leumitdb.user-management-surface.editor-surface]]'
commands: []
ui:
- '[[ui.leumitdb.login.surface]]'
- '[[ui.leumitdb.user-management.surface]]'
backend:
- '[[backend.leumitdb.self-user-controller]]'
- '[[backend.leumitdb.admin-user-controller]]'
dto:
- '[[dto.CurrentUserView]]'
- '[[dto.LoginRequest]]'
- '[[dto.LoginResponse]]'
- '[[dto.CreateUserRequest]]'
- '[[dto.UpdateUserRequest]]'
- '[[dto.UserView]]'
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]'
---

# User Admin Bridge

## Purpose

Bridge SemanticShell user-management surfaces to LeumitDB authentication, session, and admin-user APIs.

## User flow

Login creates a session; current-user and admin user screens use generated DTOs and backend API adapters; permission decisions remain LeumitDB-owned.

## Vertical slice

- [[ui.leumitdb.login.surface]]
- [[ui.leumitdb.user-management.surface]]
→ - none recorded
→ - [[backend.leumitdb.self-user-controller]]
- [[backend.leumitdb.admin-user-controller]]
→ - [[dto.CurrentUserView]]
- [[dto.LoginRequest]]
- [[dto.LoginResponse]]
- [[dto.CreateUserRequest]]
- [[dto.UpdateUserRequest]]
- [[dto.UserView]]

## Contributions

- [[contrib.leumitdb.user-management.bridge]]
- [[contrib.leumitdb.login-surface.editor-surface]]
- [[contrib.leumitdb.user-management-surface.editor-surface]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.user-admin-bridge.commands]]
- [[boundary.leumitdb.user-admin-bridge.ui-surfaces]]
- [[boundary.leumitdb.user-admin-bridge.dto-boundaries]]
- [[boundary.leumitdb.user-admin-bridge.backend-boundaries]]
- [[boundary.leumitdb.user-admin-bridge.validation]]
- [[boundary.leumitdb.user-admin-bridge.guardrails]]
- [[boundary.leumitdb.user-admin-bridge.generated-artifacts]]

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
