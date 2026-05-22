---
id: guardrail.semgrep
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run check:semgrep
command: cd implementations/leumitdb && pnpm run check:semgrep
protects:
- '[[feature.leumitdb.management]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
---

# Semgrep Boundary Rules

## Command

```bash
cd implementations/leumitdb && pnpm run check:semgrep
```

## Protects

- [[feature.leumitdb.management]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
