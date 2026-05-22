---
id: backend.leumitdb.avatica-server
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.avatica-runtime]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaServer.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]]'
---

# Avatica Server

## Purpose

Backend entity linked to [[feature.leumitdb.avatica-runtime]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaServer.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
