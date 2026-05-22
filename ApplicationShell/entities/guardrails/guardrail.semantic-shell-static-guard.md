---
id: guardrail.semantic-shell-static-guard
kind: guardrail
owner: LeumitDB
status: implementation-linked
proofStatus: implementation-linked
tool: pnpm run check:semantic-shell
command: cd implementations/leumitdb && pnpm run check:semantic-shell
protects:
- '[[feature.leumitdb.avatica-runtime]]'
- '[[feature.leumitdb.l0-import]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
---

# Semantic Shell Static Guard

## Command

```bash
cd implementations/leumitdb && pnpm run check:semantic-shell
```

## Protects

- [[feature.leumitdb.avatica-runtime]]
- [[feature.leumitdb.l0-import]]

## Notes

This page is the proof-layer node. Pages may claim `implementation-proven` only when they link to applicable guardrails.
