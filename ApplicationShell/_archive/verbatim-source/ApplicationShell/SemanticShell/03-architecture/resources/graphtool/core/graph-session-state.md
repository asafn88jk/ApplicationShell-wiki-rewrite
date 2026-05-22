---
id: resource-semantic-graphtool-graph-session-state
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: contract-reference
curationMode: mapping
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/core/contracts/GraphSessionState.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool GraphSessionState Contract

## Purpose

Curate the runtime/session side of a graph editor surface.

## Source scope

One external contract source file for donor graph session state. Use it only to map runtime UI state separate from saved graph projection data.

## What to keep

- Mode, selection, expanded/hidden/pinned node lists, filters, runtime badges, and overlay toggles belong outside the saved graph projection.
- Graph session state is UI/runtime state and can be reset without changing saved data.
- Node and edge selection maps naturally to the shell secondary selection model.

## What to drop

- Donor mode names as a fixed global enum.
- Node input storage as a generic requirement for every graph.

## Adapted spec shape

```ts
type ShellGraphSessionState = {
  graphId: string
  mode: string
  selectedNodeIds: string[]
  selectedEdgeIds: string[]
  hiddenNodeIds: string[]
  pinnedNodeIds: string[]
  filters: Record<string, unknown>
  runtimeBadges: Record<string, RuntimeBadge>
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
