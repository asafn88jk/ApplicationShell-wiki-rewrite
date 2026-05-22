---
id: feature.leumitdb.metadata-catalog
aliases:
- feature.leumitdb.metadata-catalog
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.metadata-catalog.activity]]'
- '[[contrib.leumitdb.metadata-catalog-create-editor.editor-surface]]'
- '[[contrib.leumitdb.metadata-catalog-graph.editor-surface]]'
- '[[contrib.leumitdb.metadata-catalog-objects-table.editor-surface]]'
- '[[contrib.leumitdb.metadata-catalog-tree.editor-surface]]'
- '[[contrib.leumitdb.metadata-import.command]]'
- '[[contrib.leumitdb.metadata-open-snapshot.command]]'
- '[[contrib.leumitdb.metadata-validate-snapshot.command]]'
- '[[contrib.leumitdb.relationship-open.command]]'
- '[[contrib.leumitdb.relationship-create.command]]'
- '[[contrib.leumitdb.relationship-update.command]]'
- '[[contrib.leumitdb.relationship-delete.command]]'
- '[[contrib.leumitdb.relationship-validate.command]]'
commands:
- '[[commands.ibmi.metadata.import]]'
- '[[commands.ibmi.metadata.openSnapshot]]'
- '[[commands.ibmi.metadata.validateSnapshot]]'
- '[[commands.ibmi.relationship.open]]'
- '[[commands.ibmi.relationship.create]]'
- '[[commands.ibmi.relationship.update]]'
- '[[commands.ibmi.relationship.delete]]'
- '[[commands.ibmi.relationship.validate]]'
ui:
- '[[ui.leumitdb.metadata-catalog.create-editor]]'
- '[[ui.leumitdb.metadata-catalog.graph]]'
- '[[ui.leumitdb.metadata-catalog.objects-table]]'
- '[[ui.leumitdb.metadata-catalog.tree]]'
backend:
- '[[backend.leumitdb.metadata-import-handler]]'
- '[[backend.leumitdb.metadata-open-snapshot-handler]]'
- '[[backend.leumitdb.metadata-validate-snapshot-handler]]'
- '[[backend.leumitdb.relationship-open-handler]]'
- '[[backend.leumitdb.relationship-create-handler]]'
- '[[backend.leumitdb.relationship-update-handler]]'
- '[[backend.leumitdb.relationship-delete-handler]]'
- '[[backend.leumitdb.relationship-validate-handler]]'
- '[[backend.leumitdb.metadata-catalog-controller]]'
dto:
- '[[dto.CatalogErrorResponse]]'
- '[[dto.CreateMetadataSetRequest]]'
- '[[dto.MetadataSetInputRequest]]'
- '[[dto.ReplaceMetadataSetInputsRequest]]'
- '[[dto.MetadataSetInputView]]'
- '[[dto.MetadataSetMemberView]]'
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.shacl-validation]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/03-architecture/reconciled-domain-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Metadata Catalog

## Purpose

Curate SQL-visible IBM i metadata sets and relationships as a catalog that can feed virtual database authoring.

## User flow

Open the metadata catalog activity, create a set, import metadata, inspect graph/table views, and validate resulting snapshots.

## Vertical slice

- [[ui.leumitdb.metadata-catalog.create-editor]]
- [[ui.leumitdb.metadata-catalog.graph]]
- [[ui.leumitdb.metadata-catalog.objects-table]]
- [[ui.leumitdb.metadata-catalog.tree]]
→ - [[commands.ibmi.metadata.import]]
- [[commands.ibmi.metadata.openSnapshot]]
- [[commands.ibmi.metadata.validateSnapshot]]
- [[commands.ibmi.relationship.open]]
- [[commands.ibmi.relationship.create]]
- [[commands.ibmi.relationship.update]]
- [[commands.ibmi.relationship.delete]]
- [[commands.ibmi.relationship.validate]]
→ - [[backend.leumitdb.metadata-import-handler]]
- [[backend.leumitdb.metadata-open-snapshot-handler]]
- [[backend.leumitdb.metadata-validate-snapshot-handler]]
- [[backend.leumitdb.relationship-open-handler]]
- [[backend.leumitdb.relationship-create-handler]]
- [[backend.leumitdb.relationship-update-handler]]
- [[backend.leumitdb.relationship-delete-handler]]
- [[backend.leumitdb.relationship-validate-handler]]
- [[backend.leumitdb.metadata-catalog-controller]]
→ - [[dto.CatalogErrorResponse]]
- [[dto.CreateMetadataSetRequest]]
- [[dto.MetadataSetInputRequest]]
- [[dto.ReplaceMetadataSetInputsRequest]]
- [[dto.MetadataSetInputView]]
- [[dto.MetadataSetMemberView]]
- [[dto.MetadataSetView]]
- [[dto.MetadataImportResponse]]

## Contributions

- [[contrib.leumitdb.metadata-catalog.activity]]
- [[contrib.leumitdb.metadata-catalog-create-editor.editor-surface]]
- [[contrib.leumitdb.metadata-catalog-graph.editor-surface]]
- [[contrib.leumitdb.metadata-catalog-objects-table.editor-surface]]
- [[contrib.leumitdb.metadata-catalog-tree.editor-surface]]
- [[contrib.leumitdb.metadata-import.command]]
- [[contrib.leumitdb.metadata-open-snapshot.command]]
- [[contrib.leumitdb.metadata-validate-snapshot.command]]
- [[contrib.leumitdb.relationship-open.command]]
- [[contrib.leumitdb.relationship-create.command]]
- [[contrib.leumitdb.relationship-update.command]]
- [[contrib.leumitdb.relationship-delete.command]]
- [[contrib.leumitdb.relationship-validate.command]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.metadata-catalog.commands]]
- [[boundary.leumitdb.metadata-catalog.ui-surfaces]]
- [[boundary.leumitdb.metadata-catalog.dto-boundaries]]
- [[boundary.leumitdb.metadata-catalog.backend-boundaries]]
- [[boundary.leumitdb.metadata-catalog.validation]]
- [[boundary.leumitdb.metadata-catalog.guardrails]]
- [[boundary.leumitdb.metadata-catalog.generated-artifacts]]

## Implementation links

- `backend/src/main/java/com/leumitdb/api/catalog/MetadataCatalogController.java`
- `backend/src/main/java/com/leumitdb/catalog/commands/ImportMetadataSetCommandHandler.java`
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/CreateRelationshipCommandHandler.java`
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/DeleteRelationshipCommandHandler.java`
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/OpenRelationshipCommandHandler.java`
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/UpdateRelationshipCommandHandler.java`
- `backend/src/main/java/com/leumitdb/catalog/relationships/commands/ValidateRelationshipCommandHandler.java`
- `backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java`
- `frontend/src/clients/leumitdb/api/metadataCatalog.ts`
- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`

## Guardrails

- [[guardrail.contract-pack-validation]]
- [[guardrail.shacl-validation]]
- [[guardrail.backend-maven-tests]]
- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/03-architecture/reconciled-domain-intent]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]
