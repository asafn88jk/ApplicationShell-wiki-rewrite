---
id: resource-semantic-graphtool-graph-patch
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: contract-reference
curationMode: mapping
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/core/contracts/GraphPatch.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool GraphPatch Contract

## Purpose

Curate the split between layout/session changes and saved-model authoring changes.

## Source scope

One external contract source file for donor graph patch classes. Use it only to preserve the layout/session/authoring split.

## What to keep

- Layout patches are distinct from authoring/domain patches.
- Annotation-style patches are useful as validation or review feedback, not saved changes by default.
- Patch type must be explicit so the dispatcher can route safely.

## What to drop

- Donor candidate patch naming.
- Patch payloads with unconstrained meaning at the shell boundary.

## Adapted spec shape

```ts
type GraphSurfaceChange =
  | { changeKind: 'graph.layout'; graphId: string; nodePositions: NodePosition[] }
  | { changeKind: 'graph.session'; graphId: string; patch: Partial<ShellGraphSessionState> }
  | { changeKind: 'graph.authoring'; commandId: string; payload: unknown }
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
