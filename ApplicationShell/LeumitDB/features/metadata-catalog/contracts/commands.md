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
id: boundary.leumitdb.metadata-catalog.commands
aliases:
- boundary.leumitdb.metadata-catalog.commands
links:
- '[[commands.ibmi.metadata.import]]'
- '[[commands.ibmi.metadata.openSnapshot]]'
- '[[commands.ibmi.metadata.validateSnapshot]]'
- '[[commands.ibmi.relationship.open]]'
- '[[commands.ibmi.relationship.create]]'
- '[[commands.ibmi.relationship.update]]'
- '[[commands.ibmi.relationship.delete]]'
- '[[commands.ibmi.relationship.validate]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.shacl-validation]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
---

# Commands

## Purpose

Command boundaries consumed by this feature.

## Feature

- [[feature.leumitdb.metadata-catalog]]

## Linked graph nodes

- [[commands.ibmi.metadata.import]]
- [[commands.ibmi.metadata.openSnapshot]]
- [[commands.ibmi.metadata.validateSnapshot]]
- [[commands.ibmi.relationship.open]]
- [[commands.ibmi.relationship.create]]
- [[commands.ibmi.relationship.update]]
- [[commands.ibmi.relationship.delete]]
- [[commands.ibmi.relationship.validate]]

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
