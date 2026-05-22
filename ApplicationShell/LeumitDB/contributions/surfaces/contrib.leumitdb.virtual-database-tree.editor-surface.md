---
id: contrib.leumitdb.virtual-database-tree.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.virtual-database.tree]]'
commands:
- '[[commands.ibmi.vdb.create]]'
- '[[commands.ibmi.vdb.open]]'
- '[[commands.ibmi.vdb.rename]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Databases Tree Surface Contribution

## Purpose

Binds the LeumitDB `tree` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.virtual-database.tree]]

## Commands

- [[commands.ibmi.vdb.create]]
- [[commands.ibmi.vdb.open]]
- [[commands.ibmi.vdb.rename]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
