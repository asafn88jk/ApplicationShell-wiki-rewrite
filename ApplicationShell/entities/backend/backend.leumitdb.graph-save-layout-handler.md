---
id: backend.leumitdb.graph-save-layout-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
command:
- '[[commands.ibmi.graph.saveLayout]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/graph/commands/SaveGraphLayoutCommandHandler.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.graph-save-layout-handler

## Purpose

Backend handler entity for [[commands.ibmi.graph.saveLayout]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/graph/commands/SaveGraphLayoutCommandHandler.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
