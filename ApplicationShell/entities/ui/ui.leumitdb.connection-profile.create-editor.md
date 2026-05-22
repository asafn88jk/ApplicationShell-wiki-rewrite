---
id: ui.leumitdb.connection-profile.create-editor
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.connection-profiles]]'
surfaceKind: form-details
commands: []
state:
- '[[state.connection-profile-create-draft]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]'
---

# Connection Profile Create Editor

## Purpose

LeumitDB `form-details` UI entity for [[feature.leumitdb.connection-profiles]].

## Commands

- none recorded

## State ownership

- [[state.connection-profile-create-draft]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
