---
id: backend.leumitdb.graph-reset-layout-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
command:
- '[[commands.ibmi.graph.resetLayout]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/graph/commands/ResetGraphLayoutCommandHandler.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.graph-reset-layout-handler

## Purpose

Backend handler entity for [[commands.ibmi.graph.resetLayout]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/graph/commands/ResetGraphLayoutCommandHandler.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
