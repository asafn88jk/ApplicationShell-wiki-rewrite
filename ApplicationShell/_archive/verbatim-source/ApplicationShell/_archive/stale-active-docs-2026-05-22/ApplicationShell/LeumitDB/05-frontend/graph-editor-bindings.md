---
id: leumitdb-graph-editor-bindings
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/canvas-hooks.md
  - ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-layout.md
  - ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-selection.md
  - ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-schema-tree.md
  - ApplicationShell/LeumitDB/05-frontend/resources/activity-layouts/metadata-catalog-navigation.md
  - ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-table-details.md
  - ApplicationShell/LeumitDB/05-frontend/resources/jetv3/catalog-set-editor.md
testingDeps:
  - LeumitDB frontend running
  - SemanticShell shell components implemented
  - SemanticShell graph host implemented
  - metadata set graph API implemented
  - LeumitDB metadata catalog activity implemented
---

# Graph Editor Bindings

LeumitDB uses SemanticShell `graph` host for L0 metadata catalog layout/relationships, VDB schema namespace presentation, and L2 object join/projection authoring.

Graph is an editor surface, not an activity.

See [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract|Graph Surface Contract]]. Local resource navigation is in [[ApplicationShell/LeumitDB/05-frontend/resources/activity-layouts/metadata-catalog-navigation]].

## Bindings

| binding id | node kind | graph model | modes |
|---|---|---|---|
| `metadataSet.graph` | `metadataSet` | `L0MetadataSetGraphModel` | `explore`, `author`, `layout` |
| `vdbSchemaNamespace.graph` | `vdbSchemaNamespace` | `L2L3NamespaceGraphModel` | `explore`, `review`, `layout` |
| `l2Object.graph` | `l2Object` | `L2ObjectGraphModel` | `explore`, `author`, `layout` |

## L0 metadata graph

`metadataSet.graph` renders:

- imported table/view nodes;
- schema grouping nodes;
- FK/relationship edges;
- layout state for schema-arrange;
- metadata set inspector data, including input SQL names.

Mode behavior:

| mode | behavior |
|---|---|
| `explore` | select objects, inspect columns/key tuples/overlays |
| `author` | create/update/delete manual relationships, assign object to schema namespace |
| `layout` | move nodes, move areas, arrange selected schema grouping, arrange whole graph |

Layout changes do not import or refresh metadata.

## Virtual database graphs

`vdbSchemaNamespace.graph` renders L2/L3 objects in one schema namespace. `l2Object.graph` renders joins and projections over L1/L2 inputs for one augmented object.

Mode behavior:

| mode | behavior |
|---|---|
| `explore` | inspect L2/L3 objects, inputs, joins, and usage edges |
| `author` | create/update/delete L2 join/projection edges inside `l2Object.graph` |
| `review` | inspect proposed changes before apply |
| `layout` | arrange graph without changing model definitions |

## Targets

```text
graph:node[nodeId]
graph:edge[edgeId]
graph:handle[nodeId.handleId]
graph:area[areaId]
```


UI bindings: [[ApplicationShell/LeumitDB/04-contracts/ui-bindings|ui-bindings]].

## Purpose

Define LeumitDB graph surface bindings for metadata set graph editing, schema namespace areas, manual relationships, and virtual database relationship authoring.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when relevant.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]
- [[ApplicationShell/LeumitDB/04-contracts/commands]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Backend/validation failures remain visible in the owning surface, Panel, or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation mapping

- LeumitDB contributes graph surface bindings; SemanticShell owns the graph host.
- `metadataSet.graph` uses imported metadata objects, schema namespaces as schema grouping nodes, and manual relationships as authorable edges.
- Input SQL names are set/editor properties and secondary content, not explorer nodes.
- `vdbSchemaNamespace.graph` and `l2Object.graph` use the same generic graph host but different node/edge adapters and commands.
- Graph variants are alternate variants; table variants remain the main dense editing surfaces.

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphBinding.ts` | register `metadataSet.graph` binding | planned |
| `ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphNode.tsx` | render imported object/schema grouping nodes through graph adapter seam | planned |
| `ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphEdge.tsx` | render FK/manual relationship edges | planned |
| `ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphModel.ts` | LeumitDB graph projection types | planned |
| `ApplicationShell/frontend/src/leumitdb/virtualdb/relationshipGraphBinding.ts` | register relationship authoring graph binding | planned |
| `ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraph.e2e.ts` | activity graph flow tests | planned |

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/canvas-hooks]] | React Flow composition and visual node/edge patterns | curated |
| [[ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-layout]] | schema grouping arrange behavior | curated |
| [[ApplicationShell/LeumitDB/05-frontend/resources/graphtool/database/editor-selection]] | graph selection behavior | curated |
| [[ApplicationShell/LeumitDB/05-frontend/resources/activity-layouts/metadata-catalog-navigation]] | combined activity-local navigation guide | compilation |
| [[ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-schema-tree]] | current schema display model reference, not target architecture | curated |
| [[ApplicationShell/LeumitDB/05-frontend/resources/jetv3/calcite-table-details]] | relation details display reference | curated |
| [[ApplicationShell/LeumitDB/05-frontend/resources/jetv3/catalog-set-editor]] | metadata set form behavior reference | curated |

## Related specs

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]

## Code examples

```ts
export const metadataSetGraphBinding = {
  id: 'metadataSet.graph',
  surfaceKind: 'graph',
  nodeKinds: ['metadataSet'],
  loadModel: (input: SurfaceLoadInput) => leumitDbApi.metadataSets.loadGraph(input.nodeId),
}
```

## Testing details

| Check | Type | Requires |
|---|---|---|
| selecting imported object node opens SecondarySideBar content | component/E2E | metadata graph binding + shell graph host |
| input SQL names are editable without tree nodes | E2E | metadata set editor |
| arrange selected schema grouping emits layout change only | component/E2E | graph layout command |
| create manual FK relationship dispatches declared command | E2E | command runtime + backend overlay handler |

## Open decisions

- Exact graph projection DTO names are provisional.
- Activity diagram reference: [[ApplicationShell/LeumitDB/diagrams/excalidraw/leumitdb-e2e-ui-screens.excalidraw]].


## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component.

Applicability: N/A for direct rendered UI component specification.

### Component identity

| Item | Value |
|---|---|
| Component name | N/A — support specification |
| Component type | `support spec` |
| Atomic Design level | system |
| Owner/status | LeumitDB / follows this note frontmatter |
| Reason | This note maps LeumitDB graph models to the reusable SemanticShell/React Flow graph host. The product-owned binding/adapters are not a standalone rendered component. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] for concrete metadata/VDB graph placements.
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]] for metadata graph reachability.
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]] for VDB graph reachability.
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] for the rendered graph host.

### Reachability and shell placement

N/A: this support note has no route, ActivityBar entry, ExplorerPane node, EditorArea surface id, SecondarySideBar behavior, Panel behavior, OverlayHost behavior, session prerequisite, role visibility, unauthenticated behavior, or unauthorized behavior of its own. The consuming rendered component specs listed above own those details.

### Wireframe

N/A: this support note does not render visible UI. Wireframes are required in the consuming rendered component specs.

### Visual anatomy

N/A: this support note does not define visible slots, labels, icons, toolbar groups, validation regions, progress regions, or status regions. Those are owned by consuming rendered component specs.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no behavior-bearing controls. | N/A | N/A | N/A | N/A | N/A |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered table, tree, or list. | N/A |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered overlay, menu, or popover. | N/A |

### State ownership

N/A for direct rendered state. Any local component state, shell store state, server cache state, backend-saved state, operation/progress state, generated DTO state, or third-party runtime state is owned by the consuming rendered component specs and their implementations. This note may name support assumptions only.

### Command/API map

N/A for direct user or lifecycle actions. This support note may reference command ids or contracts, but consuming rendered component specs must map every visible action to a command/API.

### Validation and security

N/A for direct runtime validation. SHACL/Jena applicability is N/A here unless a consuming semantic model component explicitly invokes it. Permission, CSRF/session, error-code mapping, and no-secret logging requirements must be proven in the consuming rendered component specs.

### Accessibility

N/A for direct ARIA, keyboard, focus, contrast, or reduced-motion behavior because no UI is rendered here. Consuming rendered component specs must define accessibility requirements.

### Design tokens and styling

N/A for direct styling because no UI is rendered here. Consuming rendered component specs must use SemanticShell primitives/tokens and define spacing, typography, color, border/radius/elevation, density, focus, error, and responsive behavior.

### Generated files and dependency links

[[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings#Required generated files manifest — 2026-05-20]] lists direct graph/surface contract dependencies.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Validate graph binding ids, node/edge target mapping, and consuming activity reachability; rendered graph controls are verified in shell host and consuming specs.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-088`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.graph.editor.bindings.open` | Graph Editor Bindings | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.graph.editor.bindings.open` | `data-testid="leumitdb.graph.editor.bindings.open"; aria-label="Open Graph Editor Bindings"` |
| `leumitdb.graph.editor.bindings.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.graph.editor.bindings.refresh` | `data-testid="leumitdb.graph.editor.bindings.refresh"` |
| `leumitdb.graph.editor.bindings.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.graph.editor.bindings.filter.local` | `data-testid="leumitdb.graph.editor.bindings.search"` |
| `leumitdb.graph.editor.bindings.list` | Graph Editor Bindings list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.graph.editor.bindings.select` | `data-testid="leumitdb.graph.editor.bindings.list"; role="tree" or role="table"` |
| `leumitdb.graph.editor.bindings.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.graph.editor.bindings.apply` | `data-testid="leumitdb.graph.editor.bindings.primary"` |
| `leumitdb.graph.editor.bindings.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.graph.editor.bindings.select` | `data-testid="leumitdb.graph.editor.bindings.details"` |
| `leumitdb.graph.editor.bindings.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.graph.editor.bindings.cancel` | `data-testid="leumitdb.graph.editor.bindings.cancel"` |
| `leumitdb.graph.editor.bindings.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.graph.editor.bindings.submit` | `data-testid="leumitdb.graph.editor.bindings.submit"` |
| `leumitdb.graph.editor.bindings.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.graph.editor.bindings.error"; role="alert"` |
| `leumitdb.graph.editor.bindings.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.graph.editor.bindings.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.graph.editor.bindings.open` | ActivityBar/Explorer/menu selection | `GraphEditorBindingsContribution.open` | `local shell selection` | `none` | `GraphEditorBindingsViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.graph.editor.bindings.refresh` | Refresh button or initial load | `GraphEditorBindingsApi.refresh` | `GET /api/leumitdb/graph-editor-bindings` | `query params from filter state` | `GraphEditorBindingsView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.graph.editor.bindings.validate` | Field blur, form submit, or explicit validate command | `GraphEditorBindingsApi.validate` | `POST /api/leumitdb/graph-editor-bindings/validate or backend validation service` | `GraphEditorBindingsRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.graph.editor.bindings.apply` | Primary action / Apply / Save / Compile | `GraphEditorBindingsApi.apply` | `POST /api/leumitdb/graph-editor-bindings` | `GraphEditorBindingsRequest` | `GraphEditorBindingsResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.graph.editor.bindings.cancel` | Cancel button or Escape | `GraphEditorBindingsDialog.cancel` | `local UI-only` | `none` | `GraphEditorBindingsViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md` plus row `IRT-088` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-088`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/graph-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/ui-bindings` | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/requirements]] | requirements input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-instance.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-session-state.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-change.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-envelope.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.invalid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.valid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/requirements]] | requirements input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/secondary-selection.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/surface-binding-manifest.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-command-bar-context-menu-drift.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-secondary-selection-retained.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-metadata-graph-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-sql-code-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-surface-bindings.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/executable-checks]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/requirements]] | requirements input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/schemas/ui-binding-manifest.schema.json]] | schema input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-missing-context-menu-command.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-secondary-binding-target.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/valid-ui-bindings.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/executable-checks]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/requirements]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-request.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-result.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/selection-ref.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/invalid-command-id.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-import-command-request.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-rejected-result.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/contract-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/executable-checks]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/gap-closure-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-088-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-088-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-088-003 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |
| GF-IRT-088-004 | N/A | Direct dependency `LeumitDB/ui-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |
| GF-IRT-088-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-088-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-088-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
