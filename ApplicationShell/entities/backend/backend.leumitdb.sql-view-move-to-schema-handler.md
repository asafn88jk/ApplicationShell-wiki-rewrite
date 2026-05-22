---
id: backend.leumitdb.sql-view-move-to-schema-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
command:
- '[[commands.ibmi.sqlView.moveToSchema]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/sqlview/commands/SqlViewApplyCommandHandlers.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.sql-view-move-to-schema-handler

## Purpose

Backend handler entity for [[commands.ibmi.sqlView.moveToSchema]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/sqlview/commands/SqlViewApplyCommandHandlers.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
