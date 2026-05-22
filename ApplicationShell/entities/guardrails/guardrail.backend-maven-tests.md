---
id: guardrail.backend-maven-tests
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run check:backend
command: cd implementations/leumitdb && pnpm run check:backend
protects:
- '[[feature.leumitdb.connection-profiles]]'
- '[[feature.leumitdb.virtual-databases]]'
- '[[feature.leumitdb.user-admin-bridge]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Backend Maven Tests

## Command

```bash
cd implementations/leumitdb && pnpm run check:backend
```

## Protects

- [[feature.leumitdb.connection-profiles]]
- [[feature.leumitdb.virtual-databases]]
- [[feature.leumitdb.user-admin-bridge]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
