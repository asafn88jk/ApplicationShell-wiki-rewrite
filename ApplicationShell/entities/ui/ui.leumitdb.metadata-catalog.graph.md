---
id: ui.leumitdb.metadata-catalog.graph
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.metadata-catalog]]'
surfaceKind: graph
commands:
- '[[commands.ibmi.relationship.open]]'
- '[[commands.ibmi.relationship.create]]'
- '[[commands.ibmi.relationship.update]]'
- '[[commands.ibmi.relationship.delete]]'
- '[[commands.ibmi.relationship.validate]]'
state:
- '[[state.metadata-catalog-selection]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
---

# Metadata Catalog Graph

## Purpose

LeumitDB `graph` UI entity for [[feature.leumitdb.metadata-catalog]].

## Commands

- [[commands.ibmi.relationship.open]]
- [[commands.ibmi.relationship.create]]
- [[commands.ibmi.relationship.update]]
- [[commands.ibmi.relationship.delete]]
- [[commands.ibmi.relationship.validate]]

## State ownership

- [[state.metadata-catalog-selection]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
