---
id: commands.ibmi.metadata.validateSnapshot
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
commandClass: preview
target: ibmi.metadataSnapshot
invocationSources:
- panelRow
- commandMenu
resultTargets:
- panel.validation
- panel.diagnostics
mutation: 'no'
triggeredBy:
- '[[ui.leumitdb.metadata-catalog.objects-table]]'
result:
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
backendHandler:
- '[[backend.leumitdb.metadata-validate-snapshot-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.metadata.validateSnapshot

## Purpose

Canonical LeumitDB command in the `preview` class for [[feature.leumitdb.metadata-catalog]].

## Triggering UI

- [[ui.leumitdb.metadata-catalog.objects-table]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.metadata-validate-snapshot-handler]]
- `backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java`

## Validation

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]

## Result

- [[dto.MetadataSetView]]
- [[dto.MetadataImportResponse]]

## Failure behavior

Failures must surface through command result DTOs, semantic validation reports, operation overlays, or shell error UI rather than bypassing the contribution runtime.

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]
