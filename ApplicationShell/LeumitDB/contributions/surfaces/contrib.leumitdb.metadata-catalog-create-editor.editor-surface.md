---
id: contrib.leumitdb.metadata-catalog-create-editor.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
ui:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
commands:
- '[[commands.ibmi.metadata.import]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
---

# Metadata Set Create Editor Surface Contribution

## Purpose

Binds the LeumitDB `form-details` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.metadata-catalog.create-editor]]

## Commands

- [[commands.ibmi.metadata.import]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
