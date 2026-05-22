---
id: contrib.leumitdb.vdb-rename.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.vdb.rename]]'
backend:
- '[[backend.leumitdb.vdb-rename-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.tree]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.vdb.rename Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.vdb.rename]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `apply`

## Backend handler

- [[backend.leumitdb.vdb-rename-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
