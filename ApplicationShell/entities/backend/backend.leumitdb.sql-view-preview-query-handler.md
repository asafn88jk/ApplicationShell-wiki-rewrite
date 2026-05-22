---
id: backend.leumitdb.sql-view-preview-query-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.virtual-databases]]'
command:
- '[[commands.ibmi.sqlView.previewQuery]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/sqlview/commands/SqlViewPreviewCommandHandlers.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.sql-view-preview-query-handler

## Purpose

Backend handler entity for [[commands.ibmi.sqlView.previewQuery]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/sqlview/commands/SqlViewPreviewCommandHandlers.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
