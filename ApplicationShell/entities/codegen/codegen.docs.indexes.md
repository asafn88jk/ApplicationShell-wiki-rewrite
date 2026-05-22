---
id: codegen.docs.indexes
kind: codegen
owner: ApplicationShell
status: implementation-proven
proofStatus: implementation-proven
source:
- ApplicationShell/**/*.md frontmatter excluding ApplicationShell/_archive/**
generator:
- ApplicationShell/tools/generate-doc-indexes.py
generatedTargets:
- ApplicationShell/indexes/Feature Index.md
- ApplicationShell/indexes/Ownership Matrix.md
- ApplicationShell/indexes/Contribution Slot Index.md
- ApplicationShell/indexes/LeumitDB Contribution Matrix.md
- ApplicationShell/indexes/Feature Contribution Index.md
- ApplicationShell/indexes/Command Inventory.md
- ApplicationShell/indexes/UI Inventory.md
- ApplicationShell/indexes/UI Command Coverage.md
- ApplicationShell/indexes/UI State Ownership.md
- ApplicationShell/indexes/DTO Inventory.md
- ApplicationShell/indexes/Backend Handler Inventory.md
- ApplicationShell/indexes/Guardrail Inventory.md
- ApplicationShell/indexes/Guardrail Gap Index.md
- ApplicationShell/indexes/Test Inventory.md
- ApplicationShell/indexes/Codegen Inventory.md
- ApplicationShell/indexes/Generated Artifact Inventory.md
- ApplicationShell/indexes/State Ownership Index.md
- ApplicationShell/indexes/Implementation Drift.md
- ApplicationShell/indexes/Unresolved Decisions.md
- ApplicationShell/indexes/Open Questions.md
consumers:
- Obsidian graph navigation
- ApplicationShell/tools/validate-doc-graph.py
guardrails:
- '[[guardrail.docs-index-fresh]]'
sourceMaterial:
- '[[_archive/verbatim-source/prompts/rewrite_as_wiki_prompt_v2]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
---

# Documentation Index Codegen

## Chain

Source artifact → generator → generated artifact → consumer → freshness guardrail.

## Source artifact

- `ApplicationShell/**/*.md frontmatter excluding ApplicationShell/_archive/**`

## Generator

- `ApplicationShell/tools/generate-doc-indexes.py`

## Generated targets

- `ApplicationShell/indexes/Feature Index.md`
- `ApplicationShell/indexes/Ownership Matrix.md`
- `ApplicationShell/indexes/Contribution Slot Index.md`
- `ApplicationShell/indexes/LeumitDB Contribution Matrix.md`
- `ApplicationShell/indexes/Feature Contribution Index.md`
- `ApplicationShell/indexes/Command Inventory.md`
- `ApplicationShell/indexes/UI Inventory.md`
- `ApplicationShell/indexes/UI Command Coverage.md`
- `ApplicationShell/indexes/UI State Ownership.md`
- `ApplicationShell/indexes/DTO Inventory.md`
- `ApplicationShell/indexes/Backend Handler Inventory.md`
- `ApplicationShell/indexes/Guardrail Inventory.md`
- `ApplicationShell/indexes/Guardrail Gap Index.md`
- `ApplicationShell/indexes/Test Inventory.md`
- `ApplicationShell/indexes/Codegen Inventory.md`
- `ApplicationShell/indexes/Generated Artifact Inventory.md`
- `ApplicationShell/indexes/State Ownership Index.md`
- `ApplicationShell/indexes/Implementation Drift.md`
- `ApplicationShell/indexes/Unresolved Decisions.md`
- `ApplicationShell/indexes/Open Questions.md`

## Consumers

- `Obsidian graph navigation`
- `ApplicationShell/tools/validate-doc-graph.py`

## Guardrails

- [[guardrail.docs-index-fresh]]

## Classification note

Generated indexes are rebuilt from page frontmatter and marked with the required generated comment.
