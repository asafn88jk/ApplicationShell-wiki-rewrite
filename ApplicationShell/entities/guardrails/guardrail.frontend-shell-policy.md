---
id: guardrail.frontend-shell-policy
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run validate:shell-policy
command: cd implementations/leumitdb && pnpm run validate:shell-policy
protects:
- '[[feature.leumitdb.management]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
---

# Frontend Shell Policy

## Command

```bash
cd implementations/leumitdb && pnpm run validate:shell-policy
```

## Protects

- [[feature.leumitdb.management]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
