---
id: commands.ibmi.vdb.activateSnapshot
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
commandClass: apply
target: vdb.snapshot
invocationSources:
- inspectorToolbar
- commandMenu
resultTargets:
- treeRefresh
- graphRefresh
- toast
mutation: 'sets active snapshot; semanticValidation: JSON Schema + SHACL/Jena before
  durable mutation or operation/job start'
triggeredBy: []
result:
- '[[dto.VirtualDatabaseSnapshot]]'
- '[[dto.VirtualDatabaseValidationResult]]'
- '[[dto.VirtualDatabaseSaveResult]]'
backendHandler:
- '[[backend.leumitdb.vdb-activate-snapshot-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.vdb.activateSnapshot

## Purpose

Canonical LeumitDB command in the `apply` class for [[feature.leumitdb.virtual-databases]].

## Triggering UI

- none recorded

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.vdb-activate-snapshot-handler]]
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
