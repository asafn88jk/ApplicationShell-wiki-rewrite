---
id: ui.leumitdb.virtual-database.sql-editor
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: code
commands:
- '[[commands.ibmi.sqlView.save]]'
- '[[commands.ibmi.sqlView.previewQuery]]'
- '[[commands.ibmi.sqlView.validate]]'
- '[[commands.ibmi.sqlView.explain]]'
- '[[commands.ibmi.sqlView.openDefinition]]'
state:
- '[[state.virtual-database-sql-draft]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Database SQL Editor

## Purpose

LeumitDB `code` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.sqlView.save]]
- [[commands.ibmi.sqlView.previewQuery]]
- [[commands.ibmi.sqlView.validate]]
- [[commands.ibmi.sqlView.explain]]
- [[commands.ibmi.sqlView.openDefinition]]

## State ownership

- [[state.virtual-database-sql-draft]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
