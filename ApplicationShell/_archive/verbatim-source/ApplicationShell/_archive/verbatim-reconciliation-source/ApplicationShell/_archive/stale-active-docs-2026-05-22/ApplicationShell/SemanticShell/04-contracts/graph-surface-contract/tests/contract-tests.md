---
id: graph-surface-contract-contract-tests
status: draft
kind: contract-test
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md
testingDeps: []
---

# Graph Surface Contract Pack Tests

## Exact schema checks

- `examples/graph-surface.valid.json` must pass `schemas/graph-surface-envelope.schema.json`.
- `examples/graph-surface.invalid.json` must fail `schemas/graph-surface-envelope.schema.json` because mode, ids, version, node, edge, layout, session, and change constraints are invalid.
- `examples/graph-surface.valid.json#/instance` must pass `schemas/graph-instance.schema.json`.
- `examples/graph-surface.valid.json#/session` must pass `schemas/graph-session-state.schema.json`.
- `examples/graph-surface.valid.json#/change` must pass `schemas/graph-surface-change.schema.json`.

## Syntax checks

- JSON syntax: `python3 -m json.tool <file>` for every `*.json` file in this pack.

## Target implementation files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSurfaceTypes.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphChangeDispatcher.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSelectionBridge.ts`
- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphAdapters.ts`

## Target test files

- `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSurfaceHost.test.tsx`

## Required assertions

- Layout changes and authoring changes remain separate change kinds.
- Session state is runtime state and does not write saved data directly.
- Render adapters receive graph node or edge props only and cannot create shell regions.
