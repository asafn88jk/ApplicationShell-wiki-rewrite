---
id: backend.leumitdb.relationship-delete-handler
kind: backend
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.metadata-catalog]]'
command:
- '[[commands.ibmi.relationship.delete]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/catalog/relationships/commands/DeleteRelationshipCommandHandler.java
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# backend.leumitdb.relationship-delete-handler

## Purpose

Backend handler entity for [[commands.ibmi.relationship.delete]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/catalog/relationships/commands/DeleteRelationshipCommandHandler.java`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.backend-maven-tests]]
