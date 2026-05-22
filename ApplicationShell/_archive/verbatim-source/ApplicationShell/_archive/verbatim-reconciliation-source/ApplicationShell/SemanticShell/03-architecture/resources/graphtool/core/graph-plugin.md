---
id: resource-semantic-graphtool-graph-plugin
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: contract-reference
curationMode: mapping
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/donors/graphtool/src/core/contracts/GraphPlugin.ts
relatedSpecs:
- ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
- ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Graphtool GraphPlugin Contract

## Purpose

Curate the extension seams needed by a shell-owned graph host.

## Source scope

One external contract source file for donor graph plugin seams. Use it only to identify constrained contribution hooks for a shell-owned host.

## What to keep

- Contribution context includes projection, session, selected node, and selected edge.
- Canvas hooks cover node/edge type mapping, connection validation, connect handling, node-change mapping, viewport actions, context-menu actions, and auto-arrange.
- Selection form and presentation hooks are useful narrow UI seams.

## What to drop

- Direct contribution ownership of shell panes or shell controls.
- Donor presentation variants as a fixed product-neutral vocabulary.
- Any dependency on the donor package namespace.

## Adapted spec shape

```ts
type GraphSurfaceContribution = {
  loadProjection(input: SurfaceLoadInput): Promise<ShellGraphInstance>
  loadSession(input: SurfaceLoadInput): Promise<ShellGraphSessionState>
  getNodePresentation?: GraphNodePresentationProvider
  getEdgePresentation?: GraphEdgePresentationProvider
  getSelectionForm?: GraphSelectionFormProvider
  validateConnection?: GraphConnectionValidator
  onConnect?: GraphConnectHandler
  onAutoArrange?: GraphArrangeHandler
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
