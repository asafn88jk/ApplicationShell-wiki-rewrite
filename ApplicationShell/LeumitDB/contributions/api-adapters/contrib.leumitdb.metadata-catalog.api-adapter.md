---
id: contrib.leumitdb.metadata-catalog.api-adapter
kind: contribution
contributionType: api-adapter
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
contributesTo: '[[slot.semantic-shell.api-adapter]]'
feature: '[[feature.leumitdb.metadata-catalog]]'
dto:
- '[[dto.MetadataSetView]]'
- '[[dto.MetadataImportResponse]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]]'
---

# Metadata Catalog API Adapter

## Purpose

Adapts generated LeumitDB API DTOs to the [[feature.leumitdb.metadata-catalog]] frontend API boundary.

## DTOs

- [[dto.MetadataSetView]]
- [[dto.MetadataImportResponse]]

## Implementation links

- `frontend/src/clients/leumitdb/api/metadataCatalog.ts`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.frontend-api-adapter-exceptions]]
