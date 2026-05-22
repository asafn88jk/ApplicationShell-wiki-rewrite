---
id: commands.ibmi.vdb.compileSnapshot
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
commandClass: operation
target: vdb.virtualDatabase
invocationSources:
- treeToolbar
- editorToolbar
- commandMenu
resultTargets:
- panel.jobs
- panel.validation
- treeRefresh
- graphRefresh
- toast
mutation: 'builds immutable snapshot; activates only when `activateAfterCompile=true`;
  semanticValidation: JSON Schema + SHACL/Jena before durable mutation or operation/job
  start'
triggeredBy:
- '[[ui.leumitdb.virtual-database.overview]]'
- '[[ui.leumitdb.vdb-compile.overlay]]'
result:
- '[[dto.VirtualDatabaseSnapshot]]'
- '[[dto.VirtualDatabaseValidationResult]]'
- '[[dto.VirtualDatabaseSaveResult]]'
backendHandler:
- '[[backend.leumitdb.vdb-compile-snapshot-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.vdb.compileSnapshot

## Purpose

Canonical LeumitDB command in the `operation` class for [[feature.leumitdb.virtual-databases]].

## Triggering UI

- [[ui.leumitdb.virtual-database.overview]]
- [[ui.leumitdb.vdb-compile.overlay]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.vdb-compile-snapshot-handler]]
- `backend/src/main/java/com/leumitdb/vdb/commands/CompileVirtualDatabaseCommandHandler.java`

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
