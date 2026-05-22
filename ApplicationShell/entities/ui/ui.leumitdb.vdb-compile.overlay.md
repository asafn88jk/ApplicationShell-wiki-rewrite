---
id: ui.leumitdb.vdb-compile.overlay
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: operation-overlay
commands:
- '[[commands.ibmi.vdb.compileSnapshot]]'
state:
- '[[state.vdb-compile-progress]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# VDB Compile Overlay

## Purpose

LeumitDB `operation-overlay` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.vdb.compileSnapshot]]

## State ownership

- [[state.vdb-compile-progress]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
