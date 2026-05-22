---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
id: boundary.leumitdb.virtual-databases.validation
aliases:
- boundary.leumitdb.virtual-databases.validation
links:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.model-dialect]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
- '[[slot.semantic-shell.semantic-validation]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.model-dialect]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# Validation and Security

## Purpose

Validation, semantic checks, permissions, and failure boundaries for this feature.

## Feature

- [[feature.leumitdb.virtual-databases]]

## Linked graph nodes

- [[guardrail.command-handler-coverage]]
- [[guardrail.model-dialect]]
- [[guardrail.backend-maven-tests]]
- [[guardrail.frontend-tests]]
- [[slot.semantic-shell.semantic-validation]]

## Implementation links

- `backend/src/main/java/com/leumitdb/api/vdb/VirtualDatabaseController.java`
- `backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java`
- `backend/src/main/java/com/leumitdb/graph/commands/ResetGraphLayoutCommandHandler.java`
- `backend/src/main/java/com/leumitdb/graph/commands/SaveGraphLayoutCommandHandler.java`
- `backend/src/main/java/com/leumitdb/graph/commands/ShellGraphCommandHandlers.java`
- `backend/src/main/java/com/leumitdb/sqlview/commands/SqlViewApplyCommandHandlers.java`
- `backend/src/main/java/com/leumitdb/sqlview/commands/SqlViewPreviewCommandHandlers.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/CompileVirtualDatabaseCommandHandler.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/CreateVirtualDatabaseCommandHandler.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/DeleteVirtualDatabaseCommandHandler.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/SaveVirtualDatabaseModelCommandHandler.java`
- `backend/src/main/java/com/leumitdb/vdb/commands/ValidateVirtualDatabaseCommandHandler.java`
- `frontend/src/clients/leumitdb/api/virtualDatabases.ts`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.model-dialect]]
- [[guardrail.backend-maven-tests]]
- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]
