---
id: ui.leumitdb.virtual-database.fields-table
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: table
commands:
- '[[commands.ibmi.column.open]]'
- '[[commands.ibmi.column.validate]]'
- '[[commands.ibmi.column.suggestMapping]]'
- '[[commands.ibmi.column.suggestFunction]]'
state:
- '[[state.virtual-database-field-table-selection]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Database Fields Table

## Purpose

LeumitDB `table` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.column.open]]
- [[commands.ibmi.column.validate]]
- [[commands.ibmi.column.suggestMapping]]
- [[commands.ibmi.column.suggestFunction]]

## State ownership

- [[state.virtual-database-field-table-selection]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
