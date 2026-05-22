---
id: ui.leumitdb.metadata-catalog.objects-table
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.metadata-catalog]]'
surfaceKind: table
commands:
- '[[commands.ibmi.metadata.openSnapshot]]'
- '[[commands.ibmi.metadata.validateSnapshot]]'
state:
- '[[state.metadata-object-table-filters]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Metadata Objects Table

## Purpose

LeumitDB `table` UI entity for [[feature.leumitdb.metadata-catalog]].

## Commands

- [[commands.ibmi.metadata.openSnapshot]]
- [[commands.ibmi.metadata.validateSnapshot]]

## State ownership

- [[state.metadata-object-table-filters]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
