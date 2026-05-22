---
id: commands.ibmi.relationship.create
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
commandClass: apply
target: vdb.column pair or graph.edge candidate
invocationSources:
- graphToolbar
- graphContextMenu
- inspectorToolbar
resultTargets:
- graphRefresh
- inspector
- panel.validation
- toast
mutation: 'creates relationship overlay after validation; semanticValidation: JSON
  Schema + SHACL/Jena before durable mutation or operation/job start'
triggeredBy:
- '[[ui.leumitdb.metadata-catalog.graph]]'
- '[[ui.leumitdb.virtual-database.graph]]'
result:
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
backendHandler:
- '[[backend.leumitdb.relationship-create-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.relationship.create

## Purpose

Canonical LeumitDB command in the `apply` class for [[feature.leumitdb.metadata-catalog]].

## Triggering UI

- [[ui.leumitdb.metadata-catalog.graph]]
- [[ui.leumitdb.virtual-database.graph]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.relationship-create-handler]]
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/CreateRelationshipCommandHandler.java`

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
