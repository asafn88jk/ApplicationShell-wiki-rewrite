---
id: contrib.leumitdb.connection-operation-overlay.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.connection-profiles]]'
ui:
- '[[ui.leumitdb.connection-operation.overlay]]'
commands:
- '[[commands.ibmi.connection.test]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Connection Operation Overlay Surface Contribution

## Purpose

Binds the LeumitDB `operation-overlay` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.connection-operation.overlay]]

## Commands

- [[commands.ibmi.connection.test]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
