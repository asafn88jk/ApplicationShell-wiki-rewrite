---
id: contrib.leumitdb.relationship-open.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
command: '[[commands.ibmi.relationship.open]]'
backend:
- '[[backend.leumitdb.relationship-open-handler]]'
ui:
- '[[ui.leumitdb.metadata-catalog.graph]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.relationship.open Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.relationship.open]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Command class

- `shell`

## Backend handler

- [[backend.leumitdb.relationship-open-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
