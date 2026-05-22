---
id: backend.leumitdb.self-user-controller
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.user-admin-bridge]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/access/SelfUserController.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/users/requirements]]'
---

# Self User Controller

## Purpose

Backend entity linked to [[feature.leumitdb.user-admin-bridge]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/access/SelfUserController.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
