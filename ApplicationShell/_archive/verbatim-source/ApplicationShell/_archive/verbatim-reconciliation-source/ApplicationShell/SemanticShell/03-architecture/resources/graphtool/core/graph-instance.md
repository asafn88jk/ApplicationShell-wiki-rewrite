---
id: resource-semantic-graphtool-graph-instance
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: contract-reference
curationMode: mapping
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/core/contracts/GraphInstance.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool GraphInstance Contract

## Purpose

Curate the graph projection shape for the generic SemanticShell graph surface.

## Source scope

One external contract source file for the donor graph instance/projection shape. Use it only to map generic graph projection fields into SemanticShell terms.

## What to keep

- Graph projection is separate from graph session state.
- Nodes and edges carry stable IDs, display labels, types, and opaque data payloads.
- Layout is part of the renderable projection and carries viewport plus node positions.
- Validation can ride with the projection as renderable issue data.

## What to drop

- Donor graph type union and donor-specific graph names.
- Candidate/evidence references and inline controls as generic requirements.
- Donor layout strategy names as required shell contract values.

## Adapted spec shape

```ts
type ShellGraphInstance = {
  graphId: string
  graphType: string
  title: string
  schemaId: string
  schemaVersion: string
  nodes: ShellGraphNode[]
  edges: ShellGraphEdge[]
  layout: ShellGraphLayout
  validation?: ValidationIssue[]
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
