---
id: semantic-shell
status: source-active
kind: index
owner: SemanticShell
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/SemanticShell/README]]"
---

# SemanticShell

SemanticShell is the reusable shell/workbench platform.

It owns generic platform behavior such as:

- shell frame and workbench layout;
- activity, explorer, editor, panel, overlay, and secondary-region concepts;
- command runtime patterns;
- editor surface hosts;
- contribution slots;
- state/event models;
- operation overlays;
- theme and UI primitives;
- platform user-management surface semantics;
- generic backend validation patterns.

SemanticShell does **not** own LeumitDB-specific IBM i, Calcite, Avatica, VDB, metadata, or function-pack behavior.

## Boundary rule

SemanticShell defines platform slots and reusable behavior. Product-specific instances belong to LeumitDB.

Examples:

| SemanticShell owns | LeumitDB contributes |
|---|---|
| command runtime rules | concrete connection/VDB/metadata commands |
| editor surface host model | connection profile forms, VDB graph/code surfaces |
| operation overlay semantics | connection-test or VDB-compile operation instances |
| user-management platform pattern | LeumitDB session/user adapter |

## Current proof

SemanticShell implementation proof is currently indirect: check the implementation guardrails under `implementations/leumitdb`, especially dependency-cruiser, Semgrep, ArchUnit, semantic-shell guard, frontend tests, and backend tests.

## Source material

Original and recovered SemanticShell material is preserved under:

- [[_archive/verbatim-reconciliation-source/ApplicationShell/SemanticShell/README]]
