---
id: guardrail.frontend-tests
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm --filter @leumitdb/frontend test
command: cd implementations/leumitdb && pnpm --filter @leumitdb/frontend test
protects:
- '[[feature.leumitdb.connection-profiles]]'
- '[[feature.leumitdb.metadata-catalog]]'
- '[[feature.leumitdb.virtual-databases]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Frontend Tests

## Command

```bash
cd implementations/leumitdb && pnpm --filter @leumitdb/frontend test
```

## Protects

- [[feature.leumitdb.connection-profiles]]
- [[feature.leumitdb.metadata-catalog]]
- [[feature.leumitdb.virtual-databases]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
