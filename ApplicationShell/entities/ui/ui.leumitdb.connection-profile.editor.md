---
id: ui.leumitdb.connection-profile.editor
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.connection-profiles]]'
surfaceKind: form-details
commands:
- '[[commands.ibmi.connection.test]]'
state:
- '[[state.connection-profile-editor-draft]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]'
---

# Connection Profile Editor

## Purpose

LeumitDB `form-details` UI entity for [[feature.leumitdb.connection-profiles]].

## Commands

- [[commands.ibmi.connection.test]]

## State ownership

- [[state.connection-profile-editor-draft]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
