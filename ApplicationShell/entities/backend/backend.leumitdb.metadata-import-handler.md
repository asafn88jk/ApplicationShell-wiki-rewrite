---
id: backend.leumitdb.metadata-import-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
command:
- '[[commands.ibmi.metadata.import]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/catalog/commands/ImportMetadataSetCommandHandler.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.metadata-import-handler

## Purpose

Backend handler entity for [[commands.ibmi.metadata.import]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/catalog/commands/ImportMetadataSetCommandHandler.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
