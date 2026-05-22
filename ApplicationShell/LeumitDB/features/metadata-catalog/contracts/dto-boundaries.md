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
id: boundary.leumitdb.metadata-catalog.dto-boundaries
aliases:
- boundary.leumitdb.metadata-catalog.dto-boundaries
links:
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
---

# DTO Boundaries

## Purpose

DTOs crossing generated frontend API, backend API, and command result boundaries.

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Linked graph nodes

- [[dto.CatalogErrorResponse]]
- [[dto.CreateMetadataSetRequest]]
- [[dto.MetadataSetInputRequest]]
- [[dto.ReplaceMetadataSetInputsRequest]]
- [[dto.MetadataSetInputView]]
- [[dto.MetadataSetMemberView]]
- [[dto.MetadataSetView]]
- [[dto.MetadataImportResponse]]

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
