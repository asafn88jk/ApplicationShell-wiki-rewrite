---
id: commands.ibmi.relationship.open
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
commandClass: shell
target: vdb.relationship or graph.edge
invocationSources:
- graphToolbar
- graphContextMenu
- inspectorToolbar
- commandMenu
resultTargets:
- inspector
- selection
mutation: 'no'
triggeredBy:
- '[[ui.leumitdb.metadata-catalog.graph]]'
result:
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
backendHandler:
- '[[backend.leumitdb.relationship-open-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.relationship.open

## Purpose

Canonical LeumitDB command in the `shell` class for [[feature.leumitdb.metadata-catalog]].

## Triggering UI

- [[ui.leumitdb.metadata-catalog.graph]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.relationship-open-handler]]
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/OpenRelationshipCommandHandler.java`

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
