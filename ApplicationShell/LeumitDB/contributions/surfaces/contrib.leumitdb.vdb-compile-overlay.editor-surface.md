---
id: contrib.leumitdb.vdb-compile-overlay.editor-surface
kind: contribution
contributionType: editor-surface-binding
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
contributesTo: '[[slot.semantic-shell.editor-surface-binding]]'
feature: '[[feature.leumitdb.virtual-databases]]'
ui:
- '[[ui.leumitdb.vdb-compile.overlay]]'
commands:
- '[[commands.ibmi.vdb.compileSnapshot]]'
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# VDB Compile Overlay Surface Contribution

## Purpose

Binds the LeumitDB `operation-overlay` surface to SemanticShell editor/surface hosting.

## UI entity

- [[ui.leumitdb.vdb-compile.overlay]]

## Commands

- [[commands.ibmi.vdb.compileSnapshot]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
