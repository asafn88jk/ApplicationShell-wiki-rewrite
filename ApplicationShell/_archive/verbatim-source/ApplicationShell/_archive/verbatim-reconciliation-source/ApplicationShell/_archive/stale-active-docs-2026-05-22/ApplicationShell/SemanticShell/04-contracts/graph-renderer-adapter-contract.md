---
id: graph-renderer-adapter-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
testingDeps:
  - ApplicationShell/frontend/scripts/validate-style-boundaries.mjs
---

# Graph Renderer Adapter Contract

Graph renderer adapters are narrow presentation seams. They may render node or edge interiors, but they do not own SemanticShell regions, command routing, overlays, data fetching, or runtime lifecycle.

## Allowed responsibilities

- Render a node or edge from constrained props.
- Apply shell-provided style tokens and style hints.
- Raise local interaction callbacks supplied by the host.

## Forbidden responsibilities

- Creating `SurfaceHostShell`, ActivityBar, Panel, OverlayHost, modal, or toast hosts.
- Importing shell layout/state internals.
- Calling backend APIs or `fetch` directly.
- Importing raw React Flow outside the approved graph runtime boundary.
- Dispatching undeclared product commands.
- Mutating graph data outside command/result flow.

## Runtime boundary

React Flow, ELK, or future graph runtimes belong behind approved SemanticShell graph host/adapter files. Product adapters receive props only.

## Current enforcement

`validate-style-boundaries.mjs` includes graph-specific checks for raw React Flow imports and shell-region creation in graph adapters.

## Related specs

- [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]]
- [[ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates]]
