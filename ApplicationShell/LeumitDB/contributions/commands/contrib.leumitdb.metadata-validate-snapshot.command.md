---
id: contrib.leumitdb.metadata-validate-snapshot.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
command: '[[commands.ibmi.metadata.validateSnapshot]]'
backend:
- '[[backend.leumitdb.metadata-validate-snapshot-handler]]'
ui:
- '[[ui.leumitdb.metadata-catalog.objects-table]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.metadata.validateSnapshot Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.metadata.validateSnapshot]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Command class

- `preview`

## Backend handler

- [[backend.leumitdb.metadata-validate-snapshot-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
