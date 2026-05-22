---
id: guardrail.dependency-cruiser
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run check:architecture
command: cd implementations/leumitdb && pnpm run check:architecture
protects:
- '[[feature.leumitdb.management]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Frontend Dependency Boundary

## Command

```bash
cd implementations/leumitdb && pnpm run check:architecture
```

## Protects

- [[feature.leumitdb.management]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
