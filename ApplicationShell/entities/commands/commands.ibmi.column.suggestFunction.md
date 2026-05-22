---
id: commands.ibmi.column.suggestFunction
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
commandClass: operation
target: vdb.column
invocationSources:
- inspectorToolbar
- commandMenu
resultTargets:
- inspector
- panel.validation
mutation: 'no direct mutation; semanticValidation: JSON Schema + SHACL/Jena before
  durable mutation or operation/job start'
triggeredBy:
- '[[ui.leumitdb.virtual-database.fields-table]]'
result:
- '[[dto.VirtualDatabaseSnapshot]]'
- '[[dto.VirtualDatabaseValidationResult]]'
- '[[dto.VirtualDatabaseSaveResult]]'
backendHandler:
- '[[backend.leumitdb.column-suggest-function-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.column.suggestFunction

## Purpose

Canonical LeumitDB command in the `operation` class for [[feature.leumitdb.virtual-databases]].

## Triggering UI

- [[ui.leumitdb.virtual-database.fields-table]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.column-suggest-function-handler]]
- `backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java`

## Validation

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]

## Result

- [[dto.VirtualDatabaseSnapshot]]
- [[dto.VirtualDatabaseValidationResult]]
- [[dto.VirtualDatabaseSaveResult]]

## Failure behavior

Failures must surface through command result DTOs, semantic validation reports, operation overlays, or shell error UI rather than bypassing the contribution runtime.

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]
