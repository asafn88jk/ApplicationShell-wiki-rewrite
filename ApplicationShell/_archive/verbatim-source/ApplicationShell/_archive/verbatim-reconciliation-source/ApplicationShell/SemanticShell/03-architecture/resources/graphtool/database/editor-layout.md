---
id: resource-semantic-graphtool-database-editor-layout
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/plugins/database-graph/editorLayout.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool Database Editor Layout

## Purpose

Curate graph layout behavior, especially area arrange and layout-only commits.

## Source scope

One external implementation source file for graph layout and arrange behavior. Use it only for generic layout-change and arrange patterns.

## What to keep

- Build connected components from nodes and edges before arranging.
- Use existing node positions as seeds when possible.
- Separate area geometry changes from table/node position changes.
- Commit arrange output as a layout change, not as a direct saved-model write.

## What to drop

- Database-specific node classes from the generic SemanticShell contract.
- Direct donor store imports and mutation functions.
- Hard-coded donor spacing constants as shell defaults.

## Adapted spec shape

```ts
type GraphArrangeHandler = (input: {
  graphId: string
  scope: 'graph' | 'area' | 'selection'
  selectedAreaId?: string | null
}) => Promise<GraphLayoutChange>
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
