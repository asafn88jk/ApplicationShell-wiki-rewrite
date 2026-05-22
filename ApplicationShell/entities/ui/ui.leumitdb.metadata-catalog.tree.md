---
id: ui.leumitdb.metadata-catalog.tree
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.metadata-catalog]]'
surfaceKind: tree
commands:
- '[[commands.ibmi.metadata.import]]'
- '[[commands.ibmi.metadata.openSnapshot]]'
state:
- '[[state.metadata-catalog-tree-selection]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Metadata Catalog Tree

## Purpose

LeumitDB `tree` UI entity for [[feature.leumitdb.metadata-catalog]].

## Commands

- [[commands.ibmi.metadata.import]]
- [[commands.ibmi.metadata.openSnapshot]]

## State ownership

- [[state.metadata-catalog-tree-selection]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
