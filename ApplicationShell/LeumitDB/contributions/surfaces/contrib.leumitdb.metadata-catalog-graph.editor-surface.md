---
id: contrib.leumitdb.metadata-catalog-graph.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
ui:
- '[[ui.leumitdb.metadata-catalog.graph]]'
commands:
- '[[commands.ibmi.relationship.open]]'
- '[[commands.ibmi.relationship.create]]'
- '[[commands.ibmi.relationship.update]]'
- '[[commands.ibmi.relationship.delete]]'
- '[[commands.ibmi.relationship.validate]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
---

# Metadata Catalog Graph Surface Contribution

## Purpose

Binds the LeumitDB `graph` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.metadata-catalog.graph]]

## Commands

- [[commands.ibmi.relationship.open]]
- [[commands.ibmi.relationship.create]]
- [[commands.ibmi.relationship.update]]
- [[commands.ibmi.relationship.delete]]
- [[commands.ibmi.relationship.validate]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
