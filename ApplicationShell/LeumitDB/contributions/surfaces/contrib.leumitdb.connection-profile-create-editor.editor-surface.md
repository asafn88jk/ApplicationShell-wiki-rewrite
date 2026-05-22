---
id: contrib.leumitdb.connection-profile-create-editor.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.connection-profiles]]'
ui:
- '[[ui.leumitdb.connection-profile.create-editor]]'
commands: []
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]'
---

# Connection Profile Create Editor Surface Contribution

## Purpose

Binds the LeumitDB `form-details` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.connection-profile.create-editor]]

## Commands

- none recorded

## Implementation links

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
