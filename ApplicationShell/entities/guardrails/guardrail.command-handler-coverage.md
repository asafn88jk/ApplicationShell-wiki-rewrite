---
id: guardrail.command-handler-coverage
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:handler-coverage
command: cd implementations/leumitdb && pnpm run contracts:handler-coverage
protects:
- '[[commands.ibmi.connection.test]]'
- '[[codegen.leumitdb.command-inventory]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/reconciled-command-api-intent]]'
---

# Command Handler Coverage

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:handler-coverage
```

## Protects

- [[commands.ibmi.connection.test]]
- [[codegen.leumitdb.command-inventory]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
