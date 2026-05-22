---
id: guardrail.contracts-check
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:check
command: cd implementations/leumitdb && pnpm run contracts:check
protects:
- '[[codegen.leumitdb.frontend-api]]'
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Contracts Check

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:check
```

## Protects

- [[codegen.leumitdb.frontend-api]]
- [[codegen.leumitdb.command-inventory]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
