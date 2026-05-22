---
id: test.leumitdb.query-safety-policy-test
kind: test
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.virtual-databases]]'
implementation:
- implementations/leumitdb/backend/src/test/java/com/leumitdb/calcite/validate/QuerySafetyPolicyTest.java
guardrails:
- '[[guardrail.backend-maven-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# test.leumitdb.query-safety-policy-test

## Purpose

Test entity linked to [[feature.leumitdb.virtual-databases]].

## Implementation path

- `implementations/leumitdb/backend/src/test/java/com/leumitdb/calcite/validate/QuerySafetyPolicyTest.java`

## Guardrail

- [[guardrail.backend-maven-tests]]
