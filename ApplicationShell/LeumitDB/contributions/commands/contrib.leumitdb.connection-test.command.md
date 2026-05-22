---
id: contrib.leumitdb.connection-test.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.connection-profiles]]'
command: '[[commands.ibmi.connection.test]]'
backend:
- '[[backend.leumitdb.connection-test-handler]]'
ui:
- '[[ui.leumitdb.connection-profile.editor]]'
- '[[ui.leumitdb.connections.tree]]'
- '[[ui.leumitdb.connection-operation.overlay]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.connection.test Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.connection.test]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.connection-profiles]]

## Command class

- `operation`

## Backend handler

- [[backend.leumitdb.connection-test-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
