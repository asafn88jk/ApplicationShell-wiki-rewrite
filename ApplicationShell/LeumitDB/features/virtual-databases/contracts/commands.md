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
id: boundary.leumitdb.virtual-databases.commands
aliases:
- boundary.leumitdb.virtual-databases.commands
links:
- '[[commands.ibmi.vdb.open]]'
- '[[commands.ibmi.vdb.create]]'
- '[[commands.ibmi.vdb.rename]]'
- '[[commands.ibmi.vdb.delete]]'
- '[[commands.ibmi.vdb.saveState]]'
- '[[commands.ibmi.vdb.validateWorkingState]]'
- '[[commands.ibmi.vdb.compileSnapshot]]'
- '[[commands.ibmi.vdb.activateSnapshot]]'
- '[[commands.ibmi.schema.open]]'
- '[[commands.ibmi.schema.create]]'
- '[[commands.ibmi.schema.rename]]'
- '[[commands.ibmi.schema.setColor]]'
- '[[commands.ibmi.schema.delete]]'
- '[[commands.ibmi.schema.validate]]'
- '[[commands.ibmi.sqlObject.open]]'
- '[[commands.ibmi.sqlView.create]]'
- '[[commands.ibmi.sqlView.save]]'
- '[[commands.ibmi.sqlView.rename]]'
- '[[commands.ibmi.sqlView.moveToSchema]]'
- '[[commands.ibmi.sqlView.delete]]'
- '[[commands.ibmi.sqlView.validate]]'
- '[[commands.ibmi.sqlView.previewQuery]]'
- '[[commands.ibmi.sqlView.explain]]'
- '[[commands.ibmi.sqlView.openDefinition]]'
- '[[commands.ibmi.column.open]]'
- '[[commands.ibmi.column.updateMapping]]'
- '[[commands.ibmi.column.validate]]'
- '[[commands.ibmi.column.suggestMapping]]'
- '[[commands.ibmi.column.suggestFunction]]'
- '[[commands.ibmi.sourceField.open]]'
- '[[commands.ibmi.graph.open]]'
- '[[commands.ibmi.graph.focusObject]]'
- '[[commands.ibmi.graph.validate]]'
- '[[commands.ibmi.graph.autoArrange]]'
- '[[commands.ibmi.graph.autoArrangeSchema]]'
- '[[commands.ibmi.graph.saveLayout]]'
- '[[commands.ibmi.graph.resetLayout]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.model-dialect]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# Commands

## Purpose

Command boundaries consumed by this feature.

## Feature

- [[feature.leumitdb.virtual-databases]]

## Linked graph nodes

- [[commands.ibmi.vdb.open]]
- [[commands.ibmi.vdb.create]]
- [[commands.ibmi.vdb.rename]]
- [[commands.ibmi.vdb.delete]]
- [[commands.ibmi.vdb.saveState]]
- [[commands.ibmi.vdb.validateWorkingState]]
- [[commands.ibmi.vdb.compileSnapshot]]
- [[commands.ibmi.vdb.activateSnapshot]]
- [[commands.ibmi.schema.open]]
- [[commands.ibmi.schema.create]]
- [[commands.ibmi.schema.rename]]
- [[commands.ibmi.schema.setColor]]
- [[commands.ibmi.schema.delete]]
- [[commands.ibmi.schema.validate]]
- [[commands.ibmi.sqlObject.open]]
- [[commands.ibmi.sqlView.create]]
- [[commands.ibmi.sqlView.save]]
- [[commands.ibmi.sqlView.rename]]
- [[commands.ibmi.sqlView.moveToSchema]]
- [[commands.ibmi.sqlView.delete]]
- [[commands.ibmi.sqlView.validate]]
- [[commands.ibmi.sqlView.previewQuery]]
- [[commands.ibmi.sqlView.explain]]
- [[commands.ibmi.sqlView.openDefinition]]
- [[commands.ibmi.column.open]]
- [[commands.ibmi.column.updateMapping]]
- [[commands.ibmi.column.validate]]
- [[commands.ibmi.column.suggestMapping]]
- [[commands.ibmi.column.suggestFunction]]
- [[commands.ibmi.sourceField.open]]
- [[commands.ibmi.graph.open]]
- [[commands.ibmi.graph.focusObject]]
- [[commands.ibmi.graph.validate]]
- [[commands.ibmi.graph.autoArrange]]
- [[commands.ibmi.graph.autoArrangeSchema]]
- [[commands.ibmi.graph.saveLayout]]
- [[commands.ibmi.graph.resetLayout]]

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
