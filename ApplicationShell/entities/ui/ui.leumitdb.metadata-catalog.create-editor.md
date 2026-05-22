---
id: ui.leumitdb.metadata-catalog.create-editor
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.metadata-catalog]]'
surfaceKind: form-details
commands:
- '[[commands.ibmi.metadata.import]]'
state:
- '[[state.metadata-set-create-draft]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
---

# Metadata Set Create Editor

## Purpose

LeumitDB `form-details` UI entity for [[feature.leumitdb.metadata-catalog]].

## Commands

- [[commands.ibmi.metadata.import]]

## State ownership

- [[state.metadata-set-create-draft]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
