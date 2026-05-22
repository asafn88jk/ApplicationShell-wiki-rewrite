---
id: backend.leumitdb.security-config
kind: backend
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.permissions]]'
implementation:
- implementations/leumitdb/backend/src/main/java/com/leumitdb/access/SecurityConfig.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/materials/LeumitDB-auth-permission-spec]]'
---

# Security Config

## Purpose

Backend entity linked to [[feature.leumitdb.permissions]].

## Implementation paths

- `implementations/leumitdb/backend/src/main/java/com/leumitdb/access/SecurityConfig.java`

## Guardrails

- [[guardrail.backend-maven-tests]]
