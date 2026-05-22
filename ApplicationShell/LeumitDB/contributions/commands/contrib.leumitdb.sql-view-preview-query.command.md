---
id: contrib.leumitdb.sql-view-preview-query.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.sqlView.previewQuery]]'
backend:
- '[[backend.leumitdb.sql-view-preview-query-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.sql-editor]]'
- '[[ui.leumitdb.virtual-database.preview-table]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.sqlView.previewQuery Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.sqlView.previewQuery]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `operation`

## Backend handler

- [[backend.leumitdb.sql-view-preview-query-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
