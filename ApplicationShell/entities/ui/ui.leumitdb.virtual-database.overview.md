---
id: ui.leumitdb.virtual-database.overview
kind: ui
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
surfaceKind: form-details
commands:
- '[[commands.ibmi.vdb.saveState]]'
- '[[commands.ibmi.vdb.compileSnapshot]]'
- '[[commands.ibmi.vdb.delete]]'
state:
- '[[state.virtual-database-draft]]'
guardrails:
- '[[guardrail.frontend-tests]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Virtual Database Overview

## Purpose

LeumitDB `form-details` UI entity for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.vdb.saveState]]
- [[commands.ibmi.vdb.compileSnapshot]]
- [[commands.ibmi.vdb.delete]]

## State ownership

- [[state.virtual-database-draft]]

## Implementation links

- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.frontend-tests]]
- [[guardrail.frontend-shell-policy]]
