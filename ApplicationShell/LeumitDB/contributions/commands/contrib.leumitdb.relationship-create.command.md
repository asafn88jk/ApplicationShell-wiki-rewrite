---
id: contrib.leumitdb.relationship-create.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
command: '[[commands.ibmi.relationship.create]]'
backend:
- '[[backend.leumitdb.relationship-create-handler]]'
ui:
- '[[ui.leumitdb.metadata-catalog.graph]]'
- '[[ui.leumitdb.virtual-database.graph]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.relationship.create Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.relationship.create]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Command class

- `apply`

## Backend handler

- [[backend.leumitdb.relationship-create-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
