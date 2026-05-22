---
id: guardrail.generated-contracts-fresh
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:check-generated
command: cd implementations/leumitdb && pnpm run contracts:check-generated
protects:
- '[[codegen.leumitdb.frontend-api]]'
- '[[generated.leumitdb.frontend-contracts]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Generated Frontend Contracts Fresh

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:check-generated
```

## Protects

- [[codegen.leumitdb.frontend-api]]
- [[generated.leumitdb.frontend-contracts]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
