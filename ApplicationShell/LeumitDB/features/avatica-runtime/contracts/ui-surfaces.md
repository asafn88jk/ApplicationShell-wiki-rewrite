---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.avatica-runtime]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]]'
- '[[_archive/verbatim-source/materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design]]'
id: boundary.leumitdb.avatica-runtime.ui-surfaces
aliases:
- boundary.leumitdb.avatica-runtime.ui-surfaces
links: []
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
---

# UI Surfaces

## Purpose

UI surfaces and shell-hosted interaction surfaces consumed by this feature.

## Feature

- [[feature.leumitdb.avatica-runtime]]

## Linked graph nodes

- none recorded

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
