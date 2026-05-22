---
id: resource-semantic-react-flow-node-resizer-types
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/xyflow/packages/react/src/additional-components/NodeResizer/types.ts
relatedSpecs:
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# React Flow Node Resizer Types

## Purpose

Curate resize behavior for graph area/container nodes.

## Source scope

One external package source file for React Flow node resize option types. Use it only to shape resize policy exposed through graph bindings.

## What to keep

- Resizable node behavior is host-controlled and emits layout/geometry changes.
- Resize handles are allowed only for node classes whose contribution binding enables them.

## What to drop

- Raw resizer prop pass-through as a public product contract.

## Adapted spec shape

```ts
type GraphNodeResizePolicy = {
  enabled: boolean
  minWidth?: number
  minHeight?: number
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
