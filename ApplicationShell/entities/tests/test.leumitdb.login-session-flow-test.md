---
id: test.leumitdb.login-session-flow-test
kind: test
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.user-admin-bridge]]'
implementation:
- implementations/leumitdb/backend/src/test/java/com/leumitdb/access/LoginSessionFlowTest.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# test.leumitdb.login-session-flow-test

## Purpose

Test entity linked to [[feature.leumitdb.user-admin-bridge]].

## Implementation path

- `implementations/leumitdb/backend/src/test/java/com/leumitdb/access/LoginSessionFlowTest.java`

## Guardrail

- [[guardrail.backend-maven-tests]]
