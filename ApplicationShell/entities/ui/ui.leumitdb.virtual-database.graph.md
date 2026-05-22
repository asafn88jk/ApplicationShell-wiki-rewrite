---
id: ui.leumitdb.virtual-database.graph
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: graph
commands:
- '[[commands.ibmi.graph.saveLayout]]'
- '[[commands.ibmi.graph.resetLayout]]'
- '[[commands.ibmi.graph.validate]]'
- '[[commands.ibmi.graph.open]]'
- '[[commands.ibmi.relationship.create]]'
state:
- '[[state.virtual-database-graph-selection]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Virtual Database Graph

## Purpose

LeumitDB `graph` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.graph.saveLayout]]
- [[commands.ibmi.graph.resetLayout]]
- [[commands.ibmi.graph.validate]]
- [[commands.ibmi.graph.open]]
- [[commands.ibmi.relationship.create]]

## State ownership

- [[state.virtual-database-graph-selection]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
