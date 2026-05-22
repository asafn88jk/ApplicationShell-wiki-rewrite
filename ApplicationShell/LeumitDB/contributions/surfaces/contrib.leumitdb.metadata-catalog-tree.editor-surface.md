---
id: contrib.leumitdb.metadata-catalog-tree.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
ui:
- '[[ui.leumitdb.metadata-catalog.tree]]'
commands:
- '[[commands.ibmi.metadata.import]]'
- '[[commands.ibmi.metadata.openSnapshot]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Metadata Catalog Tree Surface Contribution

## Purpose

Binds the LeumitDB `tree` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.metadata-catalog.tree]]

## Commands

- [[commands.ibmi.metadata.import]]
- [[commands.ibmi.metadata.openSnapshot]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
