---
title: Deprecated modules spec index
id: docs.specs.modules.deprecated-index
kind: deprecated-index
status: deprecated-view
date: 2026-05-22
tags:
  - specs
  - deprecated-view
---

# Deprecated modules spec index

The `ApplicationShell/modules/**` taxonomy reflects an older module-centric view.

Current architecture uses `ApplicationShell/` as the organizing root:

- `[[ApplicationShell/SemanticShell/README.md]]` owns reusable shell/platform concerns, including settings, user management, command runtime semantics, editor surfaces, overlays, and reusable UI primitives.
- `[[ApplicationShell/LeumitDB/README.md]]` owns LeumitDB product contributions and IBM i / Calcite / Avatica / JT400 / Jena domain concerns.

Use `[[ApplicationShell/documentation-merge-map.md]]` before treating any module spec as implementation authority. Recent implementation repo guardrails and generated contract inventories are higher authority than this deprecated module taxonomy.

## Existing module notes

- `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench.md]]` — remap to LeumitDB contribution/domain docs.
- `[[ApplicationShell/modules/automation-workbench.md]]` — classify reusable shell pieces vs product contribution pieces.
- `[[ApplicationShell/modules/ai-artifact-intake.md]]` — classify reusable intake contract vs product contribution.
- `[[ApplicationShell/modules/evidence-workbench.md]]` — flat deprecated module spec; archive or remodel before use.
