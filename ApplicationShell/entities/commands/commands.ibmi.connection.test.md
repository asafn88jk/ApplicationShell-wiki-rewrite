---
id: commands.ibmi.connection.test
kind: command
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.connection-profiles]]'
commandClass: operation
target: ibmi.connectionProfile
invocationSources:
- dialogPrimary
- commandMenu
resultTargets:
- panel.health
- panel.diagnostics
- toast
mutation: 'no virtual database mutation; semanticValidation: JSON Schema + SHACL/Jena
  before durable mutation or operation/job start'
triggeredBy:
- '[[ui.leumitdb.connection-profile.editor]]'
- '[[ui.leumitdb.connections.tree]]'
- '[[ui.leumitdb.connection-operation.overlay]]'
result:
- '[[dto.ConnectionTestResult]]'
- '[[dto.ConnectionCheckResult]]'
backendHandler:
- '[[backend.leumitdb.connection-test-handler]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
codegen:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# commands.ibmi.connection.test

## Purpose

Canonical LeumitDB command in the `operation` class for [[feature.leumitdb.connection-profiles]].

## Triggering UI

- [[ui.leumitdb.connection-profile.editor]]
- [[ui.leumitdb.connections.tree]]
- [[ui.leumitdb.connection-operation.overlay]]

## Payload

Payload shape is guarded by the command runtime and backend handler implementation.

## Backend path

- [[backend.leumitdb.connection-test-handler]]
- `backend/src/main/java/com/leumitdb/ibmi/runtime/commands/TestConnectionProfileCommandHandler.java`

## Validation

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]

## Result

- [[dto.ConnectionTestResult]]
- [[dto.ConnectionCheckResult]]

## Failure behavior

Failures must surface through command result DTOs, semantic validation reports, operation overlays, or shell error UI rather than bypassing the contribution runtime.

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]
