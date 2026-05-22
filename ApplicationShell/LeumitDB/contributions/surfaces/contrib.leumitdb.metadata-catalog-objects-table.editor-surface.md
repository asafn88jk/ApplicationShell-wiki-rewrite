---
id: contrib.leumitdb.metadata-catalog-objects-table.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
ui:
- '[[ui.leumitdb.metadata-catalog.objects-table]]'
commands:
- '[[commands.ibmi.metadata.openSnapshot]]'
- '[[commands.ibmi.metadata.validateSnapshot]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Metadata Objects Table Surface Contribution

## Purpose

Binds the LeumitDB `table` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.metadata-catalog.objects-table]]

## Commands

- [[commands.ibmi.metadata.openSnapshot]]
- [[commands.ibmi.metadata.validateSnapshot]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
