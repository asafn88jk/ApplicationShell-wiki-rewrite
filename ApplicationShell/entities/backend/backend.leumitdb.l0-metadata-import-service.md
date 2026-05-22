---
id: backend.leumitdb.l0-metadata-import-service
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.l0-import]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/L0MetadataImportService.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract]]'
---

# L0 Metadata Import Service

## Purpose

Backend entity linked to [[feature.leumitdb.l0-import]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/ibmi/metadata/L0MetadataImportService.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
