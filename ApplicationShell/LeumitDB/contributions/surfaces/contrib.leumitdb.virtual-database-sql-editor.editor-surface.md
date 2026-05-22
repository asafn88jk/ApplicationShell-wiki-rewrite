---
id: contrib.leumitdb.virtual-database-sql-editor.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.virtual-database.sql-editor]]'
commands:
- '[[commands.ibmi.sqlView.save]]'
- '[[commands.ibmi.sqlView.previewQuery]]'
- '[[commands.ibmi.sqlView.validate]]'
- '[[commands.ibmi.sqlView.explain]]'
- '[[commands.ibmi.sqlView.openDefinition]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Database SQL Editor Surface Contribution

## Purpose

Binds the LeumitDB `code` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.virtual-database.sql-editor]]

## Commands

- [[commands.ibmi.sqlView.save]]
- [[commands.ibmi.sqlView.previewQuery]]
- [[commands.ibmi.sqlView.validate]]
- [[commands.ibmi.sqlView.explain]]
- [[commands.ibmi.sqlView.openDefinition]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
