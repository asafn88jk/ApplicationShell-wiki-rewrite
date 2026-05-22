---
id: guardrail.shacl-validation
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run contracts:shacl:check
command: cd implementations/leumitdb && pnpm run contracts:shacl:check
protects:
- '[[feature.leumitdb.metadata-catalog]]'
- '[[feature.leumitdb.vdb-model]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# SHACL Validation

## Command

```bash
cd implementations/leumitdb && pnpm run contracts:shacl:check
```

## Protects

- [[feature.leumitdb.metadata-catalog]]
- [[feature.leumitdb.vdb-model]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
