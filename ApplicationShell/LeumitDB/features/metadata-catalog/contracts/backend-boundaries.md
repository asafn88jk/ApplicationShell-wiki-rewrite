---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/03-architecture/reconciled-domain-intent]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
id: boundary.leumitdb.metadata-catalog.backend-boundaries
aliases:
- boundary.leumitdb.metadata-catalog.backend-boundaries
links:
- '[[backend.leumitdb.metadata-import-handler]]'
- '[[backend.leumitdb.metadata-open-snapshot-handler]]'
- '[[backend.leumitdb.metadata-validate-snapshot-handler]]'
- '[[backend.leumitdb.relationship-open-handler]]'
- '[[backend.leumitdb.relationship-create-handler]]'
- '[[backend.leumitdb.relationship-update-handler]]'
- '[[backend.leumitdb.relationship-delete-handler]]'
- '[[backend.leumitdb.relationship-validate-handler]]'
- '[[backend.leumitdb.metadata-catalog-controller]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.shacl-validation]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Linked graph nodes

- [[backend.leumitdb.metadata-import-handler]]
- [[backend.leumitdb.metadata-open-snapshot-handler]]
- [[backend.leumitdb.metadata-validate-snapshot-handler]]
- [[backend.leumitdb.relationship-open-handler]]
- [[backend.leumitdb.relationship-create-handler]]
- [[backend.leumitdb.relationship-update-handler]]
- [[backend.leumitdb.relationship-delete-handler]]
- [[backend.leumitdb.relationship-validate-handler]]
- [[backend.leumitdb.metadata-catalog-controller]]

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
