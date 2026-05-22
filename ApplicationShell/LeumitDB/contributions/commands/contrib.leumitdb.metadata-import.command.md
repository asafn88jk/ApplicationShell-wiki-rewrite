---
id: contrib.leumitdb.metadata-import.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
command: '[[commands.ibmi.metadata.import]]'
backend:
- '[[backend.leumitdb.metadata-import-handler]]'
ui:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
- '[[ui.leumitdb.metadata-catalog.tree]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.metadata.import Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.metadata.import]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Command class

- `job`

## Backend handler

- [[backend.leumitdb.metadata-import-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
