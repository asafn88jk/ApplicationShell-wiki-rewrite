---
id: ui.leumitdb.connections.tree
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.connection-profiles]]'
surfaceKind: tree
commands:
- '[[commands.ibmi.connection.test]]'
state:
- '[[state.connections-tree-selection]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Connections Tree

## Purpose

LeumitDB `tree` UI entity for [[feature.leumitdb.connection-profiles]].

## Commands

- [[commands.ibmi.connection.test]]

## State ownership

- [[state.connections-tree-selection]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
