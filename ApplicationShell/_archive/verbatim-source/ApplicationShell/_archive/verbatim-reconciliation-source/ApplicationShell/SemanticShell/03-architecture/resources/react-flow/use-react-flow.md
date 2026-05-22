---
id: resource-semantic-react-flow-use-react-flow
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/xyflow/packages/react/src/hooks/useReactFlow.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# React Flow useReactFlow Hook

## Purpose

Curate the imperative graph host seam used by the shell-owned React Flow surface.

## Source scope

One external package source file for the React Flow hook API. Use it only to identify the shell-owned viewport and graph helper seam.

## What to keep

- The host can access viewport, node, edge, and fit-view helpers through React Flow context.
- Imperative canvas actions stay inside GraphSurfaceHost and shell graph utilities.
- Contributions receive SemanticShell context, not the raw React Flow instance by default.

## What to drop

- Direct React Flow API use from normal contribution code.
- Package-internal types as public SemanticShell contracts.

## Adapted spec shape

```ts
type GraphViewportApi = {
  fitView(): void
  setViewport(viewport: { x: number; y: number; zoom: number }): void
  getViewport(): { x: number; y: number; zoom: number }
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
