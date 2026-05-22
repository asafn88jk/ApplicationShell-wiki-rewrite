---
id: backend.leumitdb.virtual-database-controller
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/api/vdb/VirtualDatabaseController.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Virtual Database Controller

## Purpose

Backend entity linked to [[feature.leumitdb.virtual-databases]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/api/vdb/VirtualDatabaseController.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
