---
id: guardrail.model-dialect
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:model-dialect:check
command: cd implementations/leumitdb && pnpm run contracts:model-dialect:check
protects:
- '[[feature.leumitdb.vdb-model]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec]]'
---

# Model Dialect Check

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:model-dialect:check
```

## Protects

- [[feature.leumitdb.vdb-model]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
