---
id: doc-graph-system
kind: platform
owner: ApplicationShell
sourceMaterial:
- '[[_archive/verbatim-source/prompts/rewrite_as_wiki_prompt_v2]]'
- '[[_archive/verbatim-source/ApplicationShell/README]]'
status: source-active
proofStatus: source-only
---

# Documentation Graph System

## Purpose

The rewritten documentation is a graph rather than a directory-by-directory transcript of the prior source tree.

## Node roles

- Feature pages are vertical comprehension hubs.
- Contribution pages are LeumitDB product instances plugged into SemanticShell slots.
- Slot pages are SemanticShell extension points.
- Entity pages give stable identities to commands, UI surfaces, DTOs, backend handlers, guardrails, tests, codegen chains, and generated artifacts.
- Feature-local contract pages explain the contracts consumed by the feature.
- Reports expose rewrite evidence, unresolved gaps, drift, and source-material usage.

## Link discipline

Every active page has frontmatter and a `sourceMaterial` list. Active pages paraphrase; verbatim source material remains under [[_archive/verbatim-source/ApplicationShell/README]].

## Proof discipline

A page can describe intent from source material, but implementation proof requires links to current `implementations/leumitdb` paths and deterministic guardrails.
