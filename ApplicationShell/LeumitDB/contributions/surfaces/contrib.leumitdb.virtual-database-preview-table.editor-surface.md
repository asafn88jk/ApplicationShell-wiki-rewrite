---
id: contrib.leumitdb.virtual-database-preview-table.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.virtual-database.preview-table]]'
commands:
- '[[commands.ibmi.sqlView.previewQuery]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Database Preview Table Surface Contribution

## Purpose

Binds the LeumitDB `table` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.virtual-database.preview-table]]

## Commands

- [[commands.ibmi.sqlView.previewQuery]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
