---
id: semantic-shell.contribution-model
kind: platform
owner: SemanticShell
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Contribution Model

SemanticShell exposes slot pages as generic extension points. LeumitDB contribution pages are product-owned instances that bind those slots to features, commands, UI, backend, DTOs, validation, and guardrails.

## Chain

SemanticShell slot ← LeumitDB contribution ← LeumitDB feature → entity nodes.

## Required contribution fields

Each contribution page declares `contributionType`, `contributesTo`, and either `feature` or `global: true`.
