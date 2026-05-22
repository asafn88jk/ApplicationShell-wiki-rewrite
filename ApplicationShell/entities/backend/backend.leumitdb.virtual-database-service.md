---
id: backend.leumitdb.virtual-database-service
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.vdb-model]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/VirtualDatabaseService.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Virtual Database Service

## Purpose

Backend entity linked to [[feature.leumitdb.vdb-model]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/vdb/VirtualDatabaseService.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
