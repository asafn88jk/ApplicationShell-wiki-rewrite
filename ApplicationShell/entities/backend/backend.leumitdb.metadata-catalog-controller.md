---
id: backend.leumitdb.metadata-catalog-controller
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.metadata-catalog]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/api/catalog/MetadataCatalogController.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec]]'
---

# Metadata Catalog Controller

## Purpose

Backend entity linked to [[feature.leumitdb.metadata-catalog]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/api/catalog/MetadataCatalogController.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
