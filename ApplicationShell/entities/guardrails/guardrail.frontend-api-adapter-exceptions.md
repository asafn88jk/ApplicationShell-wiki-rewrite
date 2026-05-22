---
id: guardrail.frontend-api-adapter-exceptions
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:frontend-api-adapter-exceptions
command: cd implementations/leumitdb && pnpm run contracts:frontend-api-adapter-exceptions
protects:
- '[[codegen.leumitdb.frontend-api]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]]'
---

# Frontend API Adapter DTO Shadow Guard

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:frontend-api-adapter-exceptions
```

## Protects

- [[codegen.leumitdb.frontend-api]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
