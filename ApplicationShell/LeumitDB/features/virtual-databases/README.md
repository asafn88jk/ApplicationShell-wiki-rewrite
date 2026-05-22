---
id: feature.leumitdb.virtual-databases
aliases:
- feature.leumitdb.virtual-databases
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.virtual-databases.activity]]'
- '[[contrib.leumitdb.virtual-database-overview.editor-surface]]'
- '[[contrib.leumitdb.virtual-database-graph.editor-surface]]'
- '[[contrib.leumitdb.virtual-database-fields-table.editor-surface]]'
- '[[contrib.leumitdb.virtual-database-sql-editor.editor-surface]]'
- '[[contrib.leumitdb.virtual-database-preview-table.editor-surface]]'
- '[[contrib.leumitdb.virtual-database-tree.editor-surface]]'
- '[[contrib.leumitdb.vdb-compile-overlay.editor-surface]]'
- '[[contrib.leumitdb.vdb-open.command]]'
- '[[contrib.leumitdb.vdb-create.command]]'
- '[[contrib.leumitdb.vdb-rename.command]]'
- '[[contrib.leumitdb.vdb-delete.command]]'
- '[[contrib.leumitdb.vdb-save-state.command]]'
- '[[contrib.leumitdb.vdb-validate-working-state.command]]'
- '[[contrib.leumitdb.vdb-compile-snapshot.command]]'
- '[[contrib.leumitdb.vdb-activate-snapshot.command]]'
- '[[contrib.leumitdb.schema-open.command]]'
- '[[contrib.leumitdb.schema-create.command]]'
- '[[contrib.leumitdb.schema-rename.command]]'
- '[[contrib.leumitdb.schema-set-color.command]]'
- '[[contrib.leumitdb.schema-delete.command]]'
- '[[contrib.leumitdb.schema-validate.command]]'
- '[[contrib.leumitdb.sql-object-open.command]]'
- '[[contrib.leumitdb.sql-view-create.command]]'
- '[[contrib.leumitdb.sql-view-save.command]]'
- '[[contrib.leumitdb.sql-view-rename.command]]'
- '[[contrib.leumitdb.sql-view-move-to-schema.command]]'
- '[[contrib.leumitdb.sql-view-delete.command]]'
- '[[contrib.leumitdb.sql-view-validate.command]]'
- '[[contrib.leumitdb.sql-view-preview-query.command]]'
- '[[contrib.leumitdb.sql-view-explain.command]]'
- '[[contrib.leumitdb.sql-view-open-definition.command]]'
- '[[contrib.leumitdb.column-open.command]]'
- '[[contrib.leumitdb.column-update-mapping.command]]'
- '[[contrib.leumitdb.column-validate.command]]'
- '[[contrib.leumitdb.column-suggest-mapping.command]]'
- '[[contrib.leumitdb.column-suggest-function.command]]'
- '[[contrib.leumitdb.source-field-open.command]]'
- '[[contrib.leumitdb.graph-open.command]]'
- '[[contrib.leumitdb.graph-focus-object.command]]'
- '[[contrib.leumitdb.graph-validate.command]]'
- '[[contrib.leumitdb.graph-auto-arrange.command]]'
- '[[contrib.leumitdb.graph-auto-arrange-schema.command]]'
- '[[contrib.leumitdb.graph-save-layout.command]]'
- '[[contrib.leumitdb.graph-reset-layout.command]]'
commands:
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
ui:
- '[[ui.leumitdb.virtual-database.overview]]'
- '[[ui.leumitdb.virtual-database.graph]]'
- '[[ui.leumitdb.virtual-database.fields-table]]'
- '[[ui.leumitdb.virtual-database.sql-editor]]'
- '[[ui.leumitdb.virtual-database.preview-table]]'
- '[[ui.leumitdb.virtual-database.tree]]'
- '[[ui.leumitdb.vdb-compile.overlay]]'
backend:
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
dto:
- '[[dto.VirtualDatabaseErrorResponse]]'
- '[[dto.VirtualDatabaseModelRequest]]'
- '[[dto.VirtualSchemaRequest]]'
- '[[dto.VirtualObjectRequest]]'
- '[[dto.VirtualFieldRequest]]'
- '[[dto.VirtualDatabaseSnapshot]]'
- '[[dto.VirtualSchemaSnapshot]]'
- '[[dto.VirtualObjectSnapshot]]'
- '[[dto.VirtualFieldSnapshot]]'
- '[[dto.VdbValidationIssue]]'
- '[[dto.VirtualDatabaseSaveResult]]'
- '[[dto.VirtualDatabaseValidationResult]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.model-dialect]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Virtual Databases

## Purpose

Author virtual database models, inspect graph/code/table surfaces, and compile immutable snapshots for runtime use.

## User flow

Open a VDB, edit schemas and SQL views through shell surfaces, validate working state, compile a snapshot, and refresh graph/table consumers.

## Vertical slice

- [[ui.leumitdb.virtual-database.overview]]
- [[ui.leumitdb.virtual-database.graph]]
- [[ui.leumitdb.virtual-database.fields-table]]
- [[ui.leumitdb.virtual-database.sql-editor]]
- [[ui.leumitdb.virtual-database.preview-table]]
- [[ui.leumitdb.virtual-database.tree]]
- [[ui.leumitdb.vdb-compile.overlay]]
→ - [[commands.ibmi.vdb.open]]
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
→ - [[backend.leumitdb.vdb-open-handler]]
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
→ - [[dto.VirtualDatabaseErrorResponse]]
- [[dto.VirtualDatabaseModelRequest]]
- [[dto.VirtualSchemaRequest]]
- [[dto.VirtualObjectRequest]]
- [[dto.VirtualFieldRequest]]
- [[dto.VirtualDatabaseSnapshot]]
- [[dto.VirtualSchemaSnapshot]]
- [[dto.VirtualObjectSnapshot]]
- [[dto.VirtualFieldSnapshot]]
- [[dto.VdbValidationIssue]]
- [[dto.VirtualDatabaseSaveResult]]
- [[dto.VirtualDatabaseValidationResult]]

## Contributions

- [[contrib.leumitdb.virtual-databases.activity]]
- [[contrib.leumitdb.virtual-database-overview.editor-surface]]
- [[contrib.leumitdb.virtual-database-graph.editor-surface]]
- [[contrib.leumitdb.virtual-database-fields-table.editor-surface]]
- [[contrib.leumitdb.virtual-database-sql-editor.editor-surface]]
- [[contrib.leumitdb.virtual-database-preview-table.editor-surface]]
- [[contrib.leumitdb.virtual-database-tree.editor-surface]]
- [[contrib.leumitdb.vdb-compile-overlay.editor-surface]]
- [[contrib.leumitdb.vdb-open.command]]
- [[contrib.leumitdb.vdb-create.command]]
- [[contrib.leumitdb.vdb-rename.command]]
- [[contrib.leumitdb.vdb-delete.command]]
- [[contrib.leumitdb.vdb-save-state.command]]
- [[contrib.leumitdb.vdb-validate-working-state.command]]
- [[contrib.leumitdb.vdb-compile-snapshot.command]]
- [[contrib.leumitdb.vdb-activate-snapshot.command]]
- [[contrib.leumitdb.schema-open.command]]
- [[contrib.leumitdb.schema-create.command]]
- [[contrib.leumitdb.schema-rename.command]]
- [[contrib.leumitdb.schema-set-color.command]]
- [[contrib.leumitdb.schema-delete.command]]
- [[contrib.leumitdb.schema-validate.command]]
- [[contrib.leumitdb.sql-object-open.command]]
- [[contrib.leumitdb.sql-view-create.command]]
- [[contrib.leumitdb.sql-view-save.command]]
- [[contrib.leumitdb.sql-view-rename.command]]
- [[contrib.leumitdb.sql-view-move-to-schema.command]]
- [[contrib.leumitdb.sql-view-delete.command]]
- [[contrib.leumitdb.sql-view-validate.command]]
- [[contrib.leumitdb.sql-view-preview-query.command]]
- [[contrib.leumitdb.sql-view-explain.command]]
- [[contrib.leumitdb.sql-view-open-definition.command]]
- [[contrib.leumitdb.column-open.command]]
- [[contrib.leumitdb.column-update-mapping.command]]
- [[contrib.leumitdb.column-validate.command]]
- [[contrib.leumitdb.column-suggest-mapping.command]]
- [[contrib.leumitdb.column-suggest-function.command]]
- [[contrib.leumitdb.source-field-open.command]]
- [[contrib.leumitdb.graph-open.command]]
- [[contrib.leumitdb.graph-focus-object.command]]
- [[contrib.leumitdb.graph-validate.command]]
- [[contrib.leumitdb.graph-auto-arrange.command]]
- [[contrib.leumitdb.graph-auto-arrange-schema.command]]
- [[contrib.leumitdb.graph-save-layout.command]]
- [[contrib.leumitdb.graph-reset-layout.command]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.virtual-databases.commands]]
- [[boundary.leumitdb.virtual-databases.ui-surfaces]]
- [[boundary.leumitdb.virtual-databases.dto-boundaries]]
- [[boundary.leumitdb.virtual-databases.backend-boundaries]]
- [[boundary.leumitdb.virtual-databases.validation]]
- [[boundary.leumitdb.virtual-databases.guardrails]]
- [[boundary.leumitdb.virtual-databases.generated-artifacts]]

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
