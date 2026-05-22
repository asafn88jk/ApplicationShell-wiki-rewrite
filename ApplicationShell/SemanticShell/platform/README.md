---
id: semantic-shell.platform
kind: platform
owner: SemanticShell
aliases:
- SemanticShell Platform
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
status: source-active
proofStatus: source-only
---

# SemanticShell Platform

SemanticShell owns reusable workbench behavior: contribution slots, shell layout, command runtime, editor surface hosts, operation overlays, user-management semantics, theme boundaries, and validation seams.

## Platform boundary

SemanticShell defines generic slots. LeumitDB contributes product instances into those slots.

## Slot index

- [[slot.semantic-shell.activity]]
- [[slot.semantic-shell.editor-surface-binding]]
- [[slot.semantic-shell.command]]
- [[slot.semantic-shell.api-adapter]]
- [[slot.semantic-shell.operation-overlay]]
- [[slot.semantic-shell.user-management]]
- [[slot.semantic-shell.theme]]
- [[slot.semantic-shell.semantic-validation]]

## Implementation proof

SemanticShell proof is currently expressed through the LeumitDB implementation guardrails, especially [[guardrail.semantic-shell-static-guard]], [[guardrail.frontend-shell-policy]], [[guardrail.dependency-cruiser]], and [[guardrail.semgrep]].
