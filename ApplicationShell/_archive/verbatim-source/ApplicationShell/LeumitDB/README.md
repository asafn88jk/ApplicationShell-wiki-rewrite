---
id: leumitdb
status: source-active
kind: index
owner: LeumitDB
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/LeumitDB/README]]"
---

# LeumitDB

LeumitDB is the first product built on SemanticShell.

It owns product/domain behavior such as:

- IBM i connection profiles and runtime connection behavior;
- metadata catalog and L0 import behavior;
- virtual database authoring and compile/publish behavior;
- Calcite and Avatica product behavior;
- function packs;
- product permissions;
- LeumitDB-specific workbench activities, editor surfaces, commands, API adapters, and semantic validation instances.

LeumitDB consumes SemanticShell. It must not fork the generic shell layout, editor hosts, command-runtime pattern, platform validation pattern, operation overlay model, or user-management platform semantics.

## Product boundary rule

LeumitDB contributes product instances into SemanticShell platform slots:

| Product contribution | SemanticShell slot |
|---|---|
| Connections activity | activity slot |
| Metadata Catalog activity | activity slot |
| VDB graph/code/table surfaces | editor surface slots |
| IBM i and VDB commands | command slot |
| connection/VDB operation feedback | operation overlay slot |
| LeumitDB user/session adapter | user-management slot |

## Current proof

Use `implementations/leumitdb` for current implementation proof:

```bash
cd implementations/leumitdb
pnpm run check
pnpm run contracts:check
pnpm run contracts:release-gate
```

## Source material

Original and recovered LeumitDB material is preserved under:

- [[_archive/verbatim-reconciliation-source/ApplicationShell/LeumitDB/README]]
