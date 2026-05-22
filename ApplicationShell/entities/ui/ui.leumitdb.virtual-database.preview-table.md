---
id: ui.leumitdb.virtual-database.preview-table
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: table
commands:
- '[[commands.ibmi.sqlView.previewQuery]]'
state:
- '[[state.virtual-database-preview-result]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Database Preview Table

## Purpose

LeumitDB `table` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.sqlView.previewQuery]]

## State ownership

- [[state.virtual-database-preview-result]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
