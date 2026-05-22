---
id: contrib.leumitdb.virtual-database-overview.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.virtual-database.overview]]'
commands:
- '[[commands.ibmi.vdb.saveState]]'
- '[[commands.ibmi.vdb.compileSnapshot]]'
- '[[commands.ibmi.vdb.delete]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Virtual Database Overview Surface Contribution

## Purpose

Binds the LeumitDB `form-details` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.virtual-database.overview]]

## Commands

- [[commands.ibmi.vdb.saveState]]
- [[commands.ibmi.vdb.compileSnapshot]]
- [[commands.ibmi.vdb.delete]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
