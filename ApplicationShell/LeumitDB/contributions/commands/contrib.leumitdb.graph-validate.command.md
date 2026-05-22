---
id: contrib.leumitdb.graph-validate.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.graph.validate]]'
backend:
- '[[backend.leumitdb.graph-validate-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.graph]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.graph.validate Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.graph.validate]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `preview`

## Backend handler

- [[backend.leumitdb.graph-validate-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
