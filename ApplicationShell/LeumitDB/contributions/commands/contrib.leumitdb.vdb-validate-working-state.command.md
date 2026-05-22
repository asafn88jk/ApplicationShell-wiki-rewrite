---
id: contrib.leumitdb.vdb-validate-working-state.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.vdb.validateWorkingState]]'
backend:
- '[[backend.leumitdb.vdb-validate-working-state-handler]]'
ui: []
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.vdb.validateWorkingState Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.vdb.validateWorkingState]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `preview`

## Backend handler

- [[backend.leumitdb.vdb-validate-working-state-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
