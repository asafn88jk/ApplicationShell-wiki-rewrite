---
id: contrib.leumitdb.graph-auto-arrange-schema.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.graph.autoArrangeSchema]]'
backend:
- '[[backend.leumitdb.graph-auto-arrange-schema-handler]]'
ui: []
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.graph.autoArrangeSchema Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.graph.autoArrangeSchema]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `shell`

## Backend handler

- [[backend.leumitdb.graph-auto-arrange-schema-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
