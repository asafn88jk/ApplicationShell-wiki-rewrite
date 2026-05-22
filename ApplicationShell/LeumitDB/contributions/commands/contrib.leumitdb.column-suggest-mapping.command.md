---
id: contrib.leumitdb.column-suggest-mapping.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.column.suggestMapping]]'
backend:
- '[[backend.leumitdb.column-suggest-mapping-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.fields-table]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.column.suggestMapping Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.column.suggestMapping]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `operation`

## Backend handler

- [[backend.leumitdb.column-suggest-mapping-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
