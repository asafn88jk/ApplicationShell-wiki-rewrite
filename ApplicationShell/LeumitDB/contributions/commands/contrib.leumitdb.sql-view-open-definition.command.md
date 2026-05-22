---
id: contrib.leumitdb.sql-view-open-definition.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.sqlView.openDefinition]]'
backend:
- '[[backend.leumitdb.sql-view-open-definition-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.sql-editor]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.sqlView.openDefinition Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.sqlView.openDefinition]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `shell`

## Backend handler

- [[backend.leumitdb.sql-view-open-definition-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
