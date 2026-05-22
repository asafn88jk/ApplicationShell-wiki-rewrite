---
id: operation.leumitdb.vdb-compile
kind: domain
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
commands:
- '[[commands.ibmi.vdb.compileSnapshot]]'
ui:
- '[[ui.leumitdb.vdb-compile.overlay]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# VDB Compile Operation

## Purpose

Operation node linking commands, UI overlays, backend handling, and result DTOs for [[feature.leumitdb.virtual-databases]].

## Commands

- [[commands.ibmi.vdb.compileSnapshot]]

## UI

- [[ui.leumitdb.vdb-compile.overlay]]
