---
id: guardrail.contract-pack-validation
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:kernel
command: cd implementations/leumitdb && pnpm run contracts:kernel
protects:
- '[[feature.leumitdb.l0-import]]'
- '[[feature.leumitdb.avatica-runtime]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Contract Pack Validation

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:kernel
```

## Protects

- [[feature.leumitdb.l0-import]]
- [[feature.leumitdb.avatica-runtime]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
