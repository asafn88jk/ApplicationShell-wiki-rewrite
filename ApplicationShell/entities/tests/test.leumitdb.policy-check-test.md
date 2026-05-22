---
id: test.leumitdb.policy-check-test
kind: test
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
feature: '[[feature.leumitdb.management]]'
implementation:
- implementations/leumitdb/tools/policy-check/policy-check.test.mjs
guardrails:
- '[[guardrail.contracts-check]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# test.leumitdb.policy-check-test

## Purpose

Test entity linked to [[feature.leumitdb.management]].

## Implementation path

- `implementations/leumitdb/tools/policy-check/policy-check.test.mjs`

## Guardrail

- [[guardrail.contracts-check]]
