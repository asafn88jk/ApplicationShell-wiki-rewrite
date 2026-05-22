---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.avatica-runtime]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]]'
- '[[_archive/verbatim-source/materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design]]'
id: boundary.leumitdb.avatica-runtime.backend-boundaries
aliases:
- boundary.leumitdb.avatica-runtime.backend-boundaries
links:
- '[[backend.leumitdb.avatica-server]]'
- '[[backend.leumitdb.avatica-handler]]'
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.avatica-runtime]]

## Linked graph nodes

- [[backend.leumitdb.avatica-server]]
- [[backend.leumitdb.avatica-handler]]

## Implementation links

- `backend/src/main/java/com/leumitdb/avatica/LeumitDbAuthenticatingAvaticaHandler.java`
- `backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaServer.java`

## Guardrails

- [[guardrail.contract-pack-validation]]
- [[guardrail.semantic-shell-static-guard]]
- [[guardrail.backend-maven-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]]
- [[_archive/verbatim-source/materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design]]
