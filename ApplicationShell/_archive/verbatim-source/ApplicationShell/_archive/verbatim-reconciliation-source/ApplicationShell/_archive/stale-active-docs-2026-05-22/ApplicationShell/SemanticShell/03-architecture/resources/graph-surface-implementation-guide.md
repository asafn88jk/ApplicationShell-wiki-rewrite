---
id: resource-semantic-graph-surface-implementation-guide
status: draft
kind: resource
owner: SemanticShell
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-instance.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-session-state.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-patch.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-plugin.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/controls-types.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/node-resizer-types.md
  - ApplicationShell/SemanticShell/03-architecture/resources/react-flow/background-types.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md
relatedSpecs:
  - ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRendererAdapters.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphChangeDispatcher.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSelectionBridge.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRendererAdapters.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphAdapters.test.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.test.ts
implementationDeps: []
testingDeps: []
---

# Graph Surface Implementation Guide

## Purpose

Guide implementation of the product-neutral graph surface from the curated Graphtool and React Flow resource leaves.

## Inputs

- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-instance]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-session-state]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-patch]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/core/graph-plugin]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-layout]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/database/editor-selection]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/use-react-flow]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/controls-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/node-resizer-types]]
- [[ApplicationShell/SemanticShell/03-architecture/resources/react-flow/background-types]]


## Current runtime boundary — 2026-05-20

The active greenfield implementation uses `@xyflow/react` only inside approved SemanticShell graph runtime boundary files. Product code and renderer adapters must not import raw React Flow. See [[ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier]] and [[ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates]].

## Combined rule/model

- `GraphInstance` is the renderable projection loaded for a surface; it is not the saved product model.
- `GraphSessionState` carries UI/runtime choices such as mode, selection, filters, hidden nodes, and pinned nodes.
- `GraphSurfaceChange` separates layout/session updates from backend-changing authoring commands.
- Contributions expose narrow graph hooks: projection/session loaders, presentation providers, selection form provider, connection validation, connect handler, and arrange handler.
- React Flow stays inside the shell-owned graph host; contributions receive SemanticShell graph context and render-adapter props, not package internals.
- Background, controls, viewport, and resize policy are host options, not product-specific UI ownership.

## Implementation notes

- Build shared graph types before the host so editor-surface and contract tests use one model.
- Keep graph host state in the standard buckets: component state for local interaction, shell store for selection/layout/open state, server state cache for loaded projections, backend saved data for applied changes.
- Route layout changes through the graph change dispatcher; route backend-changing actions through command validation/apply flow.
- Use adapter seams for node/edge rendering only. Do not let adapters create shell regions, command bars, overlays, or stores.
- Keep area arrange generic: area membership and geometry are graph-surface data; product meaning is outside SemanticShell.

## Testing notes

- Contract checks validate graph instance/session/change shapes and reject unknown ids or unsupported kinds.
- Component checks cover host registration, projection rendering, controls/background options, resize policy, secondary selection, and adapter prop boundaries.
- E2E checks cover layout-only arrange versus authoring apply as separate paths.

## Use in specs

- [[ApplicationShell/SemanticShell/03-architecture/editor-surface-model]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]

## Open gaps

- Exact frontend package root is provisional while implementation files are not yet present.
- Exact auto-layout package is not fixed.
