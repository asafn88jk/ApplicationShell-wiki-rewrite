---
id: semantic-shell.command-runtime
kind: platform
owner: SemanticShell
status: implementation-linked
proofStatus: implementation-linked
guardrails:
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
---

# Command Runtime

## Purpose

Commands are shell-addressable intents. The product owns concrete command instances and backend handlers.

## Linked slots

- [[slot.semantic-shell.activity]]
- [[slot.semantic-shell.command]]
- [[slot.semantic-shell.editor-surface-binding]]
- [[slot.semantic-shell.surface-host]]

## Guardrails

- [[guardrail.semantic-shell-static-guard]]
- [[guardrail.frontend-shell-policy]]
