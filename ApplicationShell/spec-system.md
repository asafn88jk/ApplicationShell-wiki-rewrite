---
id: spec-system
kind: platform
owner: ApplicationShell
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/spec-system]]'
- '[[_archive/verbatim-source/prompts/rewrite_as_wiki_prompt_v2]]'
status: source-active
proofStatus: source-only
---

# Spec System

## Purpose

The spec system keeps ApplicationShell useful as source intent while preventing documentation from becoming fake implementation authority.

## Authority rule

`ApplicationShell/` contains documentation and source material. `implementations/leumitdb/` contains the current executable implementation truth.

## Current proof commands

```bash
cd implementations/leumitdb
pnpm run contracts:check
pnpm run contracts:release-gate
pnpm run check
```

## Rewrite rule

Recovered content is evaluated by content and evidence. `_archive` is only a storage location for verbatim source material.

## Deprecated proof paths

Do not treat `ApplicationShell/frontend/**`, `ApplicationShell/backend/**`, `ApplicationShell/codegen/**`, or `ApplicationShell/tools/codegen/**` as current implementation proof.
