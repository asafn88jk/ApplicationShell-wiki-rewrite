---
id: guardrail.contract-release-gate
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:release-gate
command: cd implementations/leumitdb && pnpm run contracts:release-gate
protects:
- '[[feature.leumitdb.management]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Contract Release Gate

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:release-gate
```

## Protects

- [[feature.leumitdb.management]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
