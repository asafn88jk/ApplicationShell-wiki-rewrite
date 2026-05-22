---
id: contrib.leumitdb.vdb-save-state.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.vdb.saveState]]'
backend:
- '[[backend.leumitdb.vdb-save-state-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.overview]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.vdb.saveState Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.vdb.saveState]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `apply`

## Backend handler

- [[backend.leumitdb.vdb-save-state-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
