---
id: operation.leumitdb.metadata-import
kind: domain
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.metadata-catalog]]'
commands:
- '[[commands.ibmi.metadata.import]]'
ui:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/03-architecture/reconciled-domain-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Metadata Import Operation

## Purpose

Operation node linking commands, UI overlays, backend handling, and result DTOs for [[feature.leumitdb.metadata-catalog]].

## Commands

- [[commands.ibmi.metadata.import]]

## UI

- [[ui.leumitdb.metadata-catalog.create-editor]]
