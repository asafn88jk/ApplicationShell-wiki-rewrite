---
id: ui.leumitdb.connection-operation.overlay
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.connection-profiles]]'
surfaceKind: operation-overlay
commands:
- '[[commands.ibmi.connection.test]]'
state:
- '[[state.connection-operation-progress]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Connection Operation Overlay

## Purpose

LeumitDB `operation-overlay` UI entity for [[feature.leumitdb.connection-profiles]].

## Commands

- [[commands.ibmi.connection.test]]

## State ownership

- [[state.connection-operation-progress]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
