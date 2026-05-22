---
id: commands.ibmi.metadata.import
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
commandClass: job
target: ibmi.metadataImportScope
invocationSources:
- dialogPrimary
- commandMenu
resultTargets:
- panel.jobs
- panel.diagnostics
- toast
mutation: 'creates L0 import result; semanticValidation: JSON Schema + SHACL/Jena
  before durable mutation or operation/job start'
triggeredBy:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
- '[[ui.leumitdb.metadata-catalog.tree]]'
result:
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
backendHandler:
- '[[backend.leumitdb.metadata-import-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.metadata.import

## Purpose

Canonical LeumitDB command in the `job` class for [[feature.leumitdb.metadata-catalog]].

## Triggering UI

- [[ui.leumitdb.metadata-catalog.create-editor]]
- [[ui.leumitdb.metadata-catalog.tree]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.metadata-import-handler]]
- `backend/src/main/java/com/leumitdb/catalog/commands/ImportMetadataSetCommandHandler.java`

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
