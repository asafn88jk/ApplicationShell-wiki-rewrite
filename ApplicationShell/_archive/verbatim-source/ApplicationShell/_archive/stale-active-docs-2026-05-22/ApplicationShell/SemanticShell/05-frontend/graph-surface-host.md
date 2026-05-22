---
id: semantic-shell-graph-surface-host
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/graph-command-contract.md
  - ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
  - ApplicationShell/frontend/scripts/validate-style-boundaries.mjs
---

# Graph Surface Host

SemanticShell owns the graph surface host. Products provide graph projections, declared commands, gesture mappings, and constrained render-adapter data. Product code does not create shell regions and does not import the graph runtime directly.

## Current greenfield slice

This slice implements the contract seam without adding a React Flow dependency yet:

- graph model metadata: `graphId`, `graphType`, `rendererId`, `activeMode`, `supportedModes`;
- graph nodes, areas, handles, and edges;
- secondary selections for `graphNode`, `graphArea`, `graphHandle`, and `graphEdge`;
- declared graph commands with disabled reasons;
- declared gesture-to-command mappings;
- shell-owned test IDs and style-boundary gates.

React Flow remains a successor runtime adapter behind this host boundary. Donor Graphtool modules are not imported.

## Host contract

The frontend host consumes `GraphSurfaceModel` from `surfaceTypes.ts`. The model is intentionally shell-owned until generated contract output is committed from [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]].

Required fields:

| Field | Purpose |
|---|---|
| `graphId` | Stable projection/session identifier. |
| `graphType` | Product-neutral graph category. |
| `rendererId` | Runtime/adapter identifier for evidence and diagnostics. |
| `activeMode` | Current graph mode, such as explore, author, review, or layout. |
| `supportedModes` | Modes exposed by this graph projection. |
| `nodes` | Shell-readable nodes, optional areas, and handles. |
| `edges` | Shell-readable edges, including read-only derived edges. |
| `commands` | Declared graph command affordances. |
| `gestureMappings` | Explicit runtime gesture-to-command mappings. |

## Command dispatch rule

Graph commands dispatch only through `CommandDispatcher`.

The host adds `graphId` and command target context to the payload. Disabled commands expose `data-disabled-reason` and do not dispatch.

## Gesture rule

Only declared gestures are rendered and dispatchable. Undeclared gestures are absent from the DOM and cannot bypass command governance.

## Boundary rule

- React Flow imports are allowed only inside approved graph runtime boundary files.
- Graph render adapters receive constrained node/edge props only.
- Graph render adapters must not create `SurfaceHostShell`, `OverlayHost`, Panel, ActivityBar, modal, or toast regions.

## Verification

Required commands:

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
```

## Related specs

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-command-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates]]

## Complete UI component specification — 2026-05-20

### Component identity

| Item | Value |
|---|---|
| Component name | `GraphSurfaceHost` |
| Component type | shell graph editor/viewer surface host |
| Atomic Design level | organism/surface host |
| Owner/status | SemanticShell / draft |
| Consuming component specs | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]], [[ApplicationShell/SemanticShell/04-contracts/graph-command-contract]], [[ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract]], [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No standalone route. Product activity/node selection opens a graph surface binding. |
| ActivityBar | No direct graph host entry. |
| ExplorerPane | Product graph projection nodes may open graph surface bindings. |
| EditorArea | Renders GraphSurfaceHost canvas and shell-owned graph controls. |
| SecondarySideBar | Shows selected graph node/edge/area/handle detail. |
| Panel | Shows command output, validation, graph import logs, or layout diagnostics when declared. |
| OverlayHost | Used for command dialogs, import dialogs, destructive confirmations. |
| Role visibility | Consuming product projection controls visibility and disabled reasons. |

### Wireframe

```text
EditorArea: Graph surface
┌──────────────────────────────────────────────────────────────────────────────┐
│ Toolbar: [Mode ▾] [Layout] [Fit] [Zoom -] [100%] [Zoom +] [Validate]        │
├──────────────────────────────────────────────────────────────────────────────┤
│ Graph canvas: nodes, areas, handles, edges, selection outline, minimap slot  │
│                                                                              │
│                       selected node/edge focus and gesture affordances        │
├──────────────────────────────────────────────────────────────────────────────┤
│ Status: renderer id, mode, selected count, disabled-command reason            │
└──────────────────────────────────────────────────────────────────────────────┘
SecondarySideBar: selected graph element details and command help
Panel: graph command output, import/layout/validation diagnostics
```

### Visual anatomy

| Region | Required content |
|---|---|
| Toolbar | Mode selector, layout/fit/zoom controls, declared graph commands. |
| Canvas | Renderer adapter output for nodes, areas, handles, edges, selections, gestures. |
| Status row | Renderer id, active mode, selection count, disabled-command reason. |
| Secondary detail | Details for selected graphNode, graphArea, graphHandle, or graphEdge. |
| Panel output | Command result, import output, validation or layout diagnostics. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `graph.mode` | Mode | select/dropdown | cursor | Toolbar | Changes active graph mode. | Multiple supported modes. | Single fixed mode. | graph mode state | Standard select keys | `data-testid="graph.mode"` |
| `graph.layout` | Layout | button | layout | Toolbar | Dispatches declared layout command. | Layout command enabled. | Command disabled reason. | graph command dispatcher | Enter/Space | `data-testid="graph.layout"` |
| `graph.fit` | Fit graph | button | maximize | Toolbar | Fits graph bounds in viewport. | Renderer ready and graph has bounds. | Empty graph. | renderer adapter local command | Enter/Space | `data-testid="graph.fit"` |
| `graph.zoomOut` | Zoom out | button | minus | Toolbar | Decreases zoom level. | Renderer ready and above min zoom. | Min zoom reached. | renderer adapter local command | Enter/Space | `data-testid="graph.zoomOut"` |
| `graph.zoomIn` | Zoom in | button | plus | Toolbar | Increases zoom level. | Renderer ready and below max zoom. | Max zoom reached. | renderer adapter local command | Enter/Space | `data-testid="graph.zoomIn"` |
| `graph.validate` | Validate | button | check | Toolbar | Dispatches declared graph validation command. | Validation command enabled. | Command disabled reason. | graph command dispatcher | Enter/Space | `data-testid="graph.validate"` |
| `graph.canvas` | Graph canvas | interactive canvas | none | EditorArea body | Renders graph and declared gestures. | Graph model loaded. | Loading, unsupported, or empty state. | renderer adapter events | Arrow keys and declared shortcuts | `data-testid="graph.canvas"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `graph.nodes` | node | Node | node | `nodes[]` | renderer node label and badges | renderer/search when declared | selects graphNode | empty graph state |
| `graph.edges` | edge | Edge | edge | `edges[]` | renderer edge label and style | renderer/search when declared | selects graphEdge | empty graph state |
| `graph.areas` | area | Area | group | `nodes[].areas[]` | renderer area label | renderer/search when declared | selects graphArea | absent when none |
| `graph.handles` | handle | Handle | dot | `nodes[].handles[]` | renderer handle marker | no sort | selects graphHandle | absent when none |
| `graph.commands` | command | Command | command icon | `commands[]` | toolbar/menu item with disabled reason | fixed declared order | dispatches command | hidden when no commands declared |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `graph.contextMenu` | Declared context gesture | Graph actions | Declared commands for target | First enabled item | Escape closes and returns focus | graph command dispatcher |
| `graph.importDialog` | Import command | Import graph data | Declared import fields, Cancel, Import | First field | Escape/cancel closes without mutation | graph import command |
| `graph.destructiveConfirm` | Destructive graph command | Command-specific confirmation | Warning, Cancel, Confirm | Cancel | Escape cancels | graph command dispatcher |
| `graph.tooltip` | Hover/focus target | Graph element information | Safe label, type, id, command hints | Content region | Pointer leave/blur/Escape closes | renderer adapter local state |

### State ownership

| State | Owner |
|---|---|
| Graph model | Product backend/projection contract, consumed by shell host. |
| Active mode and selection | GraphSurfaceHost shell state. |
| Renderer internals | Approved renderer adapter boundary only. |
| Gesture mappings | Graph surface contract and command dispatcher. |
| Command output | CommandDispatcher, OverlayHost, Panel. |
| Secondary selection | Shell selection store. |

### Command/API map

| UI command | Backend/API | Success behavior | Failure behavior |
|---|---|---|---|
| `graph.mode.change` | local graph state | Mode changes and commands refresh | Disabled reason shown |
| `graph.layout` | graph command contract | Canvas updates after new projection/model | Panel/overlay shows safe error |
| `graph.validate` | graph command contract | Validation markers and Panel output update | Validation failure maps to markers/Panel |
| `graph.import` | graph import command | Graph model refreshes after backend success | Import dialog shows field/global errors |
| `graph.contextCommand` | graph command dispatcher | Target command applies after backend success | Target remains selected with safe error |

### Validation and security

| Concern | Required behavior |
|---|---|
| Product boundary | Product code provides projections and commands, not shell layout or renderer imports. |
| Renderer boundary | React Flow or another renderer is isolated behind approved adapter files. |
| Gesture governance | Only declared gestures dispatch commands. |
| Secrets | Node/edge labels, tooltips, logs, and Panel output never expose credentials or session ids. |
| Disabled commands | Disabled reason is visible and command does not dispatch. |

### Accessibility

| Requirement | Required behavior |
|---|---|
| Canvas label | Graph canvas has accessible name from surface title and graph type. |
| Toolbar | Controls are keyboard reachable before canvas. |
| Selection | Selected graph element is announced through SecondarySideBar/status. |
| Context menu | Keyboard and Escape behavior follow shell DropdownMenu/Menu primitives. |
| Zoom/layout | Controls have labels and disabled reasons. |

### Design tokens and styling

| Token/primitive | Required use |
|---|---|
| Canvas background | Shell graph/canvas token, not product CSS. |
| Selection | Shell accent/focus tokens. |
| Edges/nodes | Renderer adapter receives constrained tokenized style props. |
| Toolbar | Shell Button/Select/Menu primitives. |
| Status/errors | Semantic status tokens. |

### Generated files and dependency links

| Generated file or dependency | Required link |
|---|---|
| Graph surface contract | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] |
| Graph command contract | [[ApplicationShell/SemanticShell/04-contracts/graph-command-contract]] |
| Renderer adapter contract | [[ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract]] |
| Editor surface hosts | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] |
| Quality gates | [[ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates]] |

### Acceptance criteria

- [ ] GraphSurfaceHost owns shell graph placement, controls, selection, command dispatch, and style-boundary enforcement.
- [ ] Product code provides graph projections and commands only through contracts.
- [ ] Renderer runtime imports are isolated behind approved adapter files.
- [ ] Undeclared gestures are absent and cannot dispatch commands.
- [ ] Disabled graph commands expose disabled reasons and do not dispatch.

### Verification steps

1. Render GraphSurfaceHost with a graph model and verify toolbar, canvas, status, SecondarySideBar, and Panel placement.
2. Verify node, edge, area, and handle selection updates shell secondary selection.
3. Verify declared gestures dispatch only declared commands and disabled commands do not dispatch.
4. Verify renderer imports are confined to approved adapter boundaries by style-boundary lint.
5. Run graph host unit tests, typecheck, lint, and style-boundary lint.

## Required generated files manifest — 2026-05-20

| Required implementation file | Owner | Depends on | Changes when |
|---|---|---|---|
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx` | SemanticShell | [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]] | Host controls, layout, selection, or command behavior changes. |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSurfaceTypes.ts` | SemanticShell | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | Graph model fields change. |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/rendererAdapters.ts` | SemanticShell | [[ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract]] | Renderer adapter boundary changes. |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx` | SemanticShell | this spec | Selection, gesture, command, or boundary behavior changes. |
