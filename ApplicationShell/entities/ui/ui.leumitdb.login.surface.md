---
id: ui.leumitdb.login.surface
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.user-admin-bridge]]'
surfaceKind: auth
commands: []
state:
- '[[state.leumitdb-session]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
---

# Login Surface

## Purpose

LeumitDB `auth` UI entity for [[feature.leumitdb.user-admin-bridge]].

## Commands

- none recorded

## State ownership

- [[state.leumitdb-session]]

## Implementation links

- `frontend/src/clients/leumitdb/app/LoginScreen.tsx`
- `frontend/src/shell/auth/LoginSurfaceHost.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
