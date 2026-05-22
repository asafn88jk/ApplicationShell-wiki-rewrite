---
id: resource-semantic-react-flow-controls-types
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/xyflow/packages/react/src/additional-components/Controls/types.ts
relatedSpecs:
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# React Flow Controls Types

## Purpose

Curate the optional zoom/fit/lock control surface for the shell graph host.

## Source scope

One external package source file for React Flow controls option types. Use it only to shape shell-owned graph controls.

## What to keep

- Controls are host-level UI, not contribution-owned UI.
- Control visibility is a shell option configured by the graph surface binding.

## What to drop

- Direct exposure of React Flow control props to product specs.

## Adapted spec shape

```ts
type GraphHostControls = {
  showZoom?: boolean
  showFitView?: boolean
  showInteractiveLock?: boolean
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
