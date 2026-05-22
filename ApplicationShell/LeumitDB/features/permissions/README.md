---
id: feature.leumitdb.permissions
aliases:
- feature.leumitdb.permissions
kind: feature
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions: []
commands: []
ui:
- '[[ui.leumitdb.user-management.surface]]'
backend:
- '[[backend.leumitdb.security-config]]'
dto:
- '[[dto.CurrentUserView]]'
- '[[dto.UserView]]'
guardrails:
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.generated-contracts-fresh]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
sourceMaterial:
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/object-permissions/requirements]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
---

# Permissions

## Purpose

Represent LeumitDB-specific user, object, and admin permission boundaries behind the SemanticShell user-management slot.

## User flow

User/session identity is resolved in backend access services and exposed through generated frontend DTO adapters; object-permission material remains partly source-active.

## Vertical slice

- [[ui.leumitdb.user-management.surface]]
→ - none recorded
→ - [[backend.leumitdb.security-config]]
→ - [[dto.CurrentUserView]]
- [[dto.UserView]]

## Contributions

- none recorded

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.permissions.commands]]
- [[boundary.leumitdb.permissions.ui-surfaces]]
- [[boundary.leumitdb.permissions.dto-boundaries]]
- [[boundary.leumitdb.permissions.backend-boundaries]]
- [[boundary.leumitdb.permissions.validation]]
- [[boundary.leumitdb.permissions.guardrails]]
- [[boundary.leumitdb.permissions.generated-artifacts]]

## Implementation links

- `backend/src/main/java/com/leumitdb/access/CurrentUserResolver.java`
- `backend/src/main/java/com/leumitdb/access/SecurityConfig.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
- [[guardrail.generated-contracts-fresh]]

## Source material

- [[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/object-permissions/requirements]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]
