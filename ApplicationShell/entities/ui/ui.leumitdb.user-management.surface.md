---
id: ui.leumitdb.user-management.surface
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.user-admin-bridge]]'
surfaceKind: user-management
commands: []
state:
- '[[state.user-management-admin-view]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
---

# User Management Surface

## Purpose

LeumitDB `user-management` UI entity for [[feature.leumitdb.user-admin-bridge]].

## Commands

- none recorded

## State ownership

- [[state.user-management-admin-view]]

## Implementation links

- `frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
