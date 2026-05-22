---
id: contrib.leumitdb.virtual-database-graph.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.virtual-database.graph]]'
commands:
- '[[commands.ibmi.graph.saveLayout]]'
- '[[commands.ibmi.graph.resetLayout]]'
- '[[commands.ibmi.graph.validate]]'
- '[[commands.ibmi.graph.open]]'
- '[[commands.ibmi.relationship.create]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Virtual Database Graph Surface Contribution

## Purpose

Binds the LeumitDB `graph` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.virtual-database.graph]]

## Commands

- [[commands.ibmi.graph.saveLayout]]
- [[commands.ibmi.graph.resetLayout]]
- [[commands.ibmi.graph.validate]]
- [[commands.ibmi.graph.open]]
- [[commands.ibmi.relationship.create]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
