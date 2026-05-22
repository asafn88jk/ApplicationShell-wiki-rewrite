---
id: resource-graphtool-reactflow-graph-runtime-dossier
status: draft
kind: resource
owner: SemanticShell
resourceLevel: compilation
resourceType: runtime-template
curationMode: synthesis
resourceScope: shared
sourceKind: greenfield-from-donor
sourceResources:
  - ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/SemanticShell/05-frontend/graph-surface-host.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRendererAdapters.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSelectionBridge.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphChangeDispatcher.ts
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphAdapters.test.ts
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphRuntimeAdapter.test.ts
---

# Graphtool / React Flow Graph Runtime Dossier

## Inputs

- [[ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]]

## Decision

SemanticShell uses **Outcome A: React Flow only** for the current greenfield runtime seam. Graphtool remains donor evidence and is not imported. If a successor packet claims Graphtool-specific behavior, that packet must switch to an adapted/vendor decision with source lineage.

## Package/import table

| Package/import | Allowed location | Purpose | CSS policy |
|---|---|---|---|
| `@xyflow/react` | `GraphSurfaceHost.tsx`, `graphRuntimeAdapter.ts`, approved runtime adapter files only | React Flow graph runtime components and element types | React Flow CSS must be imported only through the shell-level stylesheet decision, not product surfaces. |
| `ReactFlow`, `Background`, `Controls` | Future host implementation in `GraphSurfaceHost.tsx` only | Canvas rendering, optional background and viewport controls | Host maps style through SemanticShell tokens. |
| `Node`, `Edge` types | `graphRuntimeAdapter.ts` | DTO-to-runtime conversion | No CSS import. |

## Graph data model template

The shell model is `GraphSurfaceModel`:

- projection identity: `graphId`, `graphType`, `rendererId`;
- session/mode: `activeMode`, `supportedModes`;
- render data: `nodes`, `edges`, node areas, handles, style hints;
- governance: declared `commands`, declared `gestureMappings`.

Generated contract output may replace these handwritten types only after generated artifacts are committed and verified.

## Host template

```tsx
import { Background, Controls, ReactFlow } from '@xyflow/react'
import { toReactFlowElements } from './graphRuntimeAdapter'
import { toSecondarySelection } from './graphSelectionBridge'
import { dispatchGraphGesture } from './graphChangeDispatcher'

export function GraphSurfaceHost(props: SurfaceHostProps<GraphSurfaceModel>) {
  const model = props.model
  const elements = model ? toReactFlowElements(model) : { nodes: [], edges: [] }

  return (
    <SurfaceHostShell {...props}>
      <ReactFlow
        nodes={elements.nodes}
        edges={elements.edges}
        onNodeClick={(_, node) => props.onSecondarySelectionChange(toSecondarySelection({ kind: 'node', id: node.id }))}
        onEdgeClick={(_, edge) => props.onSecondarySelectionChange(toSecondarySelection({ kind: 'edge', id: edge.id }))}
        onConnect={(connection) => {
          const mapping = model?.gestureMappings?.find((candidate) => candidate.gesture === 'connect')
          if (model && mapping) dispatchGraphGesture(model.graphId, mapping, props.commandDispatcher)
        }}
        fitView
      >
        <Background />
        <Controls showInteractive={false} />
      </ReactFlow>
    </SurfaceHostShell>
  )
}
```

## Graphtool-to-SemanticShell mapping

| Graphtool concept | SemanticShell concept | Rule |
|---|---|---|
| `GraphInstance` | `GraphSurfaceModel` / future generated graph envelope | Projection only; not saved product model. |
| `GraphSessionState` | active mode, viewport, selected element, filters | Session state stays separate from persisted data. |
| `GraphPatch` | graph command or layout/session change | Backend-changing actions dispatch declared commands. |
| plugin canvas callbacks | `gestureMappings` + `CommandDispatcher` | No direct product mutation from host/runtime. |
| database graph layout | runtime adapter position/layout inputs | Layout-only changes are separate from authoring commands. |
| database selection | `SecondarySelection` graph variants | Panel/sidebar consume shell selection, not renderer internals. |

## State management

| State bucket | Owner | Persistence |
|---|---|---|
| Projection nodes/edges | product/generated projection provider | refresh from backend/product data |
| Mode/session | SemanticShell graph host/session adapter | runtime/session only unless command persists it |
| Layout changes | graph change dispatcher | layout-only command or session update |
| Authoring commands | command runtime | backend verdict final |
| Viewport | React Flow runtime adapter | session-only by default |
| Selection | `graphSelectionBridge` -> shell secondary selection | shell runtime state |

## Failure behavior

| Failure | Required behavior |
|---|---|
| missing node id | reject projection in validator or render unsupported state with issue id |
| dangling edge | render validation issue; do not create runtime edge if endpoint missing |
| unsupported node type | use default shell node renderer and emit warning issue |
| invalid handle | block connect gesture and expose disabled reason |
| version mismatch | show surface error state and keep saved data unchanged |
| arrange failure | surface command result error in Panel/validation area |
| command rejection | rollback optimistic visuals and show backend verdict |

## Dependency impact

| Change | Coupled files/tests |
|---|---|
| React Flow version/API changes | `package.json`, lockfile, `graphRuntimeAdapter.ts`, runtime tests, style-boundary allow list |
| Graphtool behavior claim | import plan, source lineage file, adapter tests, UX review, donor evidence |
| generated graph contracts land | `surfaceTypes.ts`, graph host tests, codegen manifest, contract examples |

## Verification

```bash
rg -n "@xyflow/react" ApplicationShell/frontend/src/semantic-shell/surfaces/graph ApplicationShell/frontend/package.json
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/surfaces/graph
pnpm --dir ApplicationShell/frontend lint:style-boundaries
```
