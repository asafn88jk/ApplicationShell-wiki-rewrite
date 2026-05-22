---
id: contrib.leumitdb.connections-tree.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.connection-profiles]]'
ui:
- '[[ui.leumitdb.connections.tree]]'
commands:
- '[[commands.ibmi.connection.test]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Connections Tree Surface Contribution

## Purpose

Binds the LeumitDB `tree` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.connections.tree]]

## Commands

- [[commands.ibmi.connection.test]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
