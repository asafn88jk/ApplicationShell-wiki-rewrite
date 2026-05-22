---
id: backend.leumitdb.vdb-activate-snapshot-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
command:
- '[[commands.ibmi.vdb.activateSnapshot]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.vdb-activate-snapshot-handler

## Purpose

Backend handler entity for [[commands.ibmi.vdb.activateSnapshot]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/commands/CanonicalSurfaceCommandHandlers.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
