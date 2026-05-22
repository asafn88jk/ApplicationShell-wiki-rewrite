---
id: contrib.leumitdb.user-management-surface.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.user-admin-bridge]]'
ui:
- '[[ui.leumitdb.user-management.surface]]'
commands: []
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
---

# User Management Surface Surface Contribution

## Purpose

Binds the LeumitDB `user-management` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.user-management.surface]]

## Commands

- none recorded

## Implementation links

- `frontend/src/shell/user-management/UserManagementSurfaceHost.tsx`
