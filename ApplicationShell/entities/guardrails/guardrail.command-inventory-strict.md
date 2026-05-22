---
id: guardrail.command-inventory-strict
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:command-inventory:check
command: cd implementations/leumitdb && pnpm run contracts:command-inventory:check
protects:
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# Command Inventory Strict

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:command-inventory:check
```

## Protects

- [[codegen.leumitdb.command-inventory]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
