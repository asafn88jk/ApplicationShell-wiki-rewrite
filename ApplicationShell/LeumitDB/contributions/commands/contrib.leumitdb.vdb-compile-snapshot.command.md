---
id: contrib.leumitdb.vdb-compile-snapshot.command
kind: contribution
contributionType: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.command]]'
feature: '[[feature.leumitdb.virtual-databases]]'
command: '[[commands.ibmi.vdb.compileSnapshot]]'
backend:
- '[[backend.leumitdb.vdb-compile-snapshot-handler]]'
ui:
- '[[ui.leumitdb.virtual-database.overview]]'
- '[[ui.leumitdb.vdb-compile.overlay]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.vdb.compileSnapshot Command Contribution

## Purpose

Contributes the product command [[commands.ibmi.vdb.compileSnapshot]] into [[slot.semantic-shell.command]].

## Feature

- [[feature.leumitdb.virtual-databases]]

## Command class

- `operation`

## Backend handler

- [[backend.leumitdb.vdb-compile-snapshot-handler]]

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]
