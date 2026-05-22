---
id: ui.leumitdb.virtual-database.tree
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: tree
commands:
- '[[commands.ibmi.vdb.create]]'
- '[[commands.ibmi.vdb.open]]'
- '[[commands.ibmi.vdb.rename]]'
state:
- '[[state.virtual-database-tree-selection]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Databases Tree

## Purpose

LeumitDB `tree` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.vdb.create]]
- [[commands.ibmi.vdb.open]]
- [[commands.ibmi.vdb.rename]]

## State ownership

- [[state.virtual-database-tree-selection]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
