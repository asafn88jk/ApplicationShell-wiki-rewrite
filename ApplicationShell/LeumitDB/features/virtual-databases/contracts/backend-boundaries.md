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
id: boundary.leumitdb.virtual-databases.backend-boundaries
aliases:
- boundary.leumitdb.virtual-databases.backend-boundaries
links:
- '[[backend.leumitdb.vdb-open-handler]]'
- '[[backend.leumitdb.vdb-create-handler]]'
- '[[backend.leumitdb.vdb-rename-handler]]'
- '[[backend.leumitdb.vdb-delete-handler]]'
- '[[backend.leumitdb.vdb-save-state-handler]]'
- '[[backend.leumitdb.vdb-validate-working-state-handler]]'
- '[[backend.leumitdb.vdb-compile-snapshot-handler]]'
- '[[backend.leumitdb.vdb-activate-snapshot-handler]]'
- '[[backend.leumitdb.schema-open-handler]]'
- '[[backend.leumitdb.schema-create-handler]]'
- '[[backend.leumitdb.schema-rename-handler]]'
- '[[backend.leumitdb.schema-set-color-handler]]'
- '[[backend.leumitdb.schema-delete-handler]]'
- '[[backend.leumitdb.schema-validate-handler]]'
- '[[backend.leumitdb.sql-object-open-handler]]'
- '[[backend.leumitdb.sql-view-create-handler]]'
- '[[backend.leumitdb.sql-view-save-handler]]'
- '[[backend.leumitdb.sql-view-rename-handler]]'
- '[[backend.leumitdb.sql-view-move-to-schema-handler]]'
- '[[backend.leumitdb.sql-view-delete-handler]]'
- '[[backend.leumitdb.sql-view-validate-handler]]'
- '[[backend.leumitdb.sql-view-preview-query-handler]]'
- '[[backend.leumitdb.sql-view-explain-handler]]'
- '[[backend.leumitdb.sql-view-open-definition-handler]]'
- '[[backend.leumitdb.column-open-handler]]'
- '[[backend.leumitdb.column-update-mapping-handler]]'
- '[[backend.leumitdb.column-validate-handler]]'
- '[[backend.leumitdb.column-suggest-mapping-handler]]'
- '[[backend.leumitdb.column-suggest-function-handler]]'
- '[[backend.leumitdb.source-field-open-handler]]'
- '[[backend.leumitdb.graph-open-handler]]'
- '[[backend.leumitdb.graph-focus-object-handler]]'
- '[[backend.leumitdb.graph-validate-handler]]'
- '[[backend.leumitdb.graph-auto-arrange-handler]]'
- '[[backend.leumitdb.graph-auto-arrange-schema-handler]]'
- '[[backend.leumitdb.graph-save-layout-handler]]'
- '[[backend.leumitdb.graph-reset-layout-handler]]'
- '[[backend.leumitdb.virtual-database-controller]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.model-dialect]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.virtual-databases]]

## Linked graph nodes

- [[backend.leumitdb.vdb-open-handler]]
- [[backend.leumitdb.vdb-create-handler]]
- [[backend.leumitdb.vdb-rename-handler]]
- [[backend.leumitdb.vdb-delete-handler]]
- [[backend.leumitdb.vdb-save-state-handler]]
- [[backend.leumitdb.vdb-validate-working-state-handler]]
- [[backend.leumitdb.vdb-compile-snapshot-handler]]
- [[backend.leumitdb.vdb-activate-snapshot-handler]]
- [[backend.leumitdb.schema-open-handler]]
- [[backend.leumitdb.schema-create-handler]]
- [[backend.leumitdb.schema-rename-handler]]
- [[backend.leumitdb.schema-set-color-handler]]
- [[backend.leumitdb.schema-delete-handler]]
- [[backend.leumitdb.schema-validate-handler]]
- [[backend.leumitdb.sql-object-open-handler]]
- [[backend.leumitdb.sql-view-create-handler]]
- [[backend.leumitdb.sql-view-save-handler]]
- [[backend.leumitdb.sql-view-rename-handler]]
- [[backend.leumitdb.sql-view-move-to-schema-handler]]
- [[backend.leumitdb.sql-view-delete-handler]]
- [[backend.leumitdb.sql-view-validate-handler]]
- [[backend.leumitdb.sql-view-preview-query-handler]]
- [[backend.leumitdb.sql-view-explain-handler]]
- [[backend.leumitdb.sql-view-open-definition-handler]]
- [[backend.leumitdb.column-open-handler]]
- [[backend.leumitdb.column-update-mapping-handler]]
- [[backend.leumitdb.column-validate-handler]]
- [[backend.leumitdb.column-suggest-mapping-handler]]
- [[backend.leumitdb.column-suggest-function-handler]]
- [[backend.leumitdb.source-field-open-handler]]
- [[backend.leumitdb.graph-open-handler]]
- [[backend.leumitdb.graph-focus-object-handler]]
- [[backend.leumitdb.graph-validate-handler]]
- [[backend.leumitdb.graph-auto-arrange-handler]]
- [[backend.leumitdb.graph-auto-arrange-schema-handler]]
- [[backend.leumitdb.graph-save-layout-handler]]
- [[backend.leumitdb.graph-reset-layout-handler]]
- [[backend.leumitdb.virtual-database-controller]]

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
