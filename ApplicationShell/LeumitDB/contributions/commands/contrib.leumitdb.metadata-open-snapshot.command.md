---
id: contrib.leumitdb.metadata-open-snapshot.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
command: '[[commands.ibmi.metadata.openSnapshot]]'
backend:
- '[[backend.leumitdb.metadata-open-snapshot-handler]]'
ui:
- '[[ui.leumitdb.metadata-catalog.objects-table]]'
- '[[ui.leumitdb.metadata-catalog.tree]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.metadata.openSnapshot Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.metadata.openSnapshot]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Command class

- `shell`

## Backend handler

- [[backend.leumitdb.metadata-open-snapshot-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
