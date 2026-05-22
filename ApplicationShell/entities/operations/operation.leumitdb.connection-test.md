---
id: operation.leumitdb.connection-test
kind: domain
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.connection-profiles]]'
commands:
- '[[commands.ibmi.connection.test]]'
ui:
- '[[ui.leumitdb.connection-operation.overlay]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Connection Test Operation

## Purpose

Operation node linking commands, UI overlays, backend handling, and result DTOs for [[feature.leumitdb.connection-profiles]].

## Commands

- [[commands.ibmi.connection.test]]

## UI

- [[ui.leumitdb.connection-operation.overlay]]
