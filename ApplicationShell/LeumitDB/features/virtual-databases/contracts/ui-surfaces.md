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
id: boundary.leumitdb.virtual-databases.ui-surfaces
aliases:
- boundary.leumitdb.virtual-databases.ui-surfaces
links:
- '[[ui.leumitdb.virtual-database.overview]]'
- '[[ui.leumitdb.virtual-database.graph]]'
- '[[ui.leumitdb.virtual-database.fields-table]]'
- '[[ui.leumitdb.virtual-database.sql-editor]]'
- '[[ui.leumitdb.virtual-database.preview-table]]'
- '[[ui.leumitdb.virtual-database.tree]]'
- '[[ui.leumitdb.vdb-compile.overlay]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.model-dialect]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# UI Surfaces

## Purpose

UI surfaces and shell-hosted interaction surfaces consumed by this feature.

## Feature

- [[feature.leumitdb.virtual-databases]]

## Linked graph nodes

- [[ui.leumitdb.virtual-database.overview]]
- [[ui.leumitdb.virtual-database.graph]]
- [[ui.leumitdb.virtual-database.fields-table]]
- [[ui.leumitdb.virtual-database.sql-editor]]
- [[ui.leumitdb.virtual-database.preview-table]]
- [[ui.leumitdb.virtual-database.tree]]
- [[ui.leumitdb.vdb-compile.overlay]]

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
