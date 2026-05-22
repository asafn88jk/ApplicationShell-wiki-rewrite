---
id: contrib.leumitdb.virtual-database-fields-table.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.virtual-database.fields-table]]'
commands:
- '[[commands.ibmi.column.open]]'
- '[[commands.ibmi.column.validate]]'
- '[[commands.ibmi.column.suggestMapping]]'
- '[[commands.ibmi.column.suggestFunction]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Database Fields Table Surface Contribution

## Purpose

Binds the LeumitDB `table` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.virtual-database.fields-table]]

## Commands

- [[commands.ibmi.column.open]]
- [[commands.ibmi.column.validate]]
- [[commands.ibmi.column.suggestMapping]]
- [[commands.ibmi.column.suggestFunction]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
