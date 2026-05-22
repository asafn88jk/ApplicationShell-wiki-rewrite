---
id: contrib.leumitdb.login-surface.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.user-admin-bridge]]'
ui:
- '[[ui.leumitdb.login.surface]]'
commands: []
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
---

# Login Surface Surface Contribution

## Purpose

Binds the LeumitDB `auth` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.login.surface]]

## Commands

- none recorded

## Implementation links

- `frontend/src/clients/leumitdb/app/LoginScreen.tsx`
- `frontend/src/shell/auth/LoginSurfaceHost.tsx`
