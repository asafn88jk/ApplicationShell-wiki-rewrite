---
id: editor-surface-model
status: draft
kind: architecture
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md
  - ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md
testingDeps:
  - EditorSurfaceHost implemented
  - surface host registry implemented
  - React Flow graph host implemented
---

# Editor Surface Model

SemanticShell renders editor surfaces. Contributions bind domain data and commands to those surfaces.

A contribution does not provide an arbitrary React pane for normal editors. It provides a surface binding:

```text
explorer node class
  -> editor surface set
  -> active surface variant
  -> editor surface kind
  -> load model/projection
  -> render options
  -> commands
  -> variant-specific secondary content
  -> validation target mapping
  -> typed changes
```

The shell owns the host, layout, theme, command bars, context menus, secondary sidebar, and overlay host.

The contribution owns the domain model, command behavior, validation rules, and narrow render adapters where a generic surface needs them.

## Initial surface kinds

| Surface kind | Primary package | Used for |
|---|---|---|
| `form-details` | JSON Forms pattern over shadcn controls | structured object editors |
| `table` | TanStack Table | row/column editors, result grids, issue lists |
| `code` | CodeMirror 6 | SQL, JSON, DSL, text artifacts |
| `graph` | React Flow | graph projections, visual authoring, layout |

All surface kinds use the same lifecycle:

```text
open node
  -> load surface model
  -> render host
  -> user edits/selects/commands
  -> emit typed change or command request
  -> backend/contribution validates and applies
  -> reload or patch surface model
```

## Editor surface sets and variants

A node class resolves to one editor surface set. The set may expose several declared variants, such as graph, table, form, or code.

```text
selected explorer node
  -> node class
  -> editor surface set
  -> active variant
  -> surface host
  -> variant-specific secondary content
```

Rules:

- one node class has one surface set;
- a surface set has one default variant;
- only one variant is active in `EditorArea` at a time;
- variant switching does not change primary selection;
- switching variant clears secondary selection unless the target variant declares an explicit selection mapping;
- SecondarySideBar content is selected by active variant and secondary selection, not by node class alone;
- dirty variants must prompt or save/discard before switching.

This keeps the shell controlled while allowing real work surfaces such as graph presentation, filtered table editing, and code authoring for the same selected node.

## Surface model vs saved model

A surface model is what the UI needs to render and edit.

It may be:

- a form data object
- a table row set
- a code document
- a graph projection

A surface model is not automatically the saved model. The saved model belongs to the product backend or contribution. Surfaces emit typed changes; they do not write saved data directly.

## Graph as reference surface

Graph is the reference because it exercises the full contract:

- primary selection from explorer
- secondary selection inside the active graph variant
- custom node/edge display
- layout state
- authoring commands
- connection validation
- auto-arrange
- inspector forms
- mode-specific behavior

Graph donor usage is structured in the implementation sections below. The donor provides ideas for graph instance/session/patch/plugin contracts and database graph rendering, but SemanticShell adapts only the generic surface host patterns.

## Narrow render adapters

Contributions may provide React only through constrained seams:

- graph node renderer
- graph edge renderer
- table cell renderer
- form field renderer
- code language extension
- small empty/loading/error renderers if needed

They do not own shell regions, panes, activity layout, settings UI, or command bars.

## Purpose

Define how SemanticShell hosts reusable editor surfaces and how contributions bind data, commands, validation, and narrow render adapters into those surfaces.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation details

- Surface hosts live in SemanticShell frontend code and are selected by `surfaceKind` from registered surface bindings.
- Contributions load surface models and provide commands/validation mappings; they do not provide arbitrary panes for normal editors.
- Graph is the reference surface because it uses primary selection, secondary selection, layout state, render adapters, command routing, validation, and overlay/panel feedback in one host.
- Graphtool donor usage is limited to generic graph contract/lifecycle ideas. Product assumptions in the donor database graph are not copied into SemanticShell.
- React Flow is the graph host package; CodeMirror 6, TanStack Table, and form-details rendering follow the same surface lifecycle.

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/frontend/src/semantic-shell/surfaces/EditorSurfaceHost.tsx` | Resolve active primary selection to surface binding and host component | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/editorSurfaceRegistry.ts` | Register surface kinds and contribution bindings | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts` | Shared `SurfaceModel`, `SurfaceContext`, `SurfaceChange`, host props | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/form/FormDetailsSurfaceHost.tsx` | Shell-owned form/details host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/table/TableSurfaceHost.tsx` | Shell-owned table host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx` | Shell-owned CodeMirror host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx` | Shell-owned React Flow graph host | planned |
| `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphSurfaceTypes.ts` | Graph surface model/session/change types | planned |

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide]] | graph surface implementation navigation across curated one-source leaves | compilation guide |

The guide links the individual Graphtool and React Flow resource leaves used by this spec.

## Related specs

- [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/SemanticShell/05-frontend/components/editor-area]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]

## Code examples

```ts
editorSurfaceRegistry.registerHost({
  kind: 'graph',
  component: GraphSurfaceHost,
})

editorSurfaceRegistry.registerBinding({
  id: 'example.graph',
  surfaceKind: 'graph',
  nodeKinds: ['exampleNode'],
  loadModel: async input => exampleApi.loadGraphSurface(input.nodeId),
})
```

## Testing details

| Check | Type | Requires |
|---|---|---|
| unknown `surfaceKind` renders unsupported surface state | component | EditorSurfaceHost implemented |
| graph binding renders GraphSurfaceHost | component | graph host registered |
| secondary selection emitted by active variant opens matching SecondarySideBar content | component/E2E | shell store + surface host |
| switching surface variant clears or maps secondary selection | component/E2E | EditorArea variant switcher |
| backend-changing surface command dispatches command runtime | E2E | command runtime + backend command handler |

## Open decisions

- Exact frontend package root is provisional while `ApplicationShell/frontend` is empty.
- Whether surface host packages live under one package or separate workspaces is not decided.


## Reusable code editor surface

The `code` editor surface is a SemanticShell host backed by CodeMirror 6.

SemanticShell owns the editor host, language registry, completion provider registry, issue provider registry, command dispatch, dirty/read-only state, and code-range secondary selection.

Contributions supply language/provider ids and product APIs. SQL and Java use the same shell host.

Contract: [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]].

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-201`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.editor.surface.model.open` | Editor Surface Model | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.editor.surface.model.open` | `data-testid="shell.editor.surface.model.open"; aria-label="Open Editor Surface Model"` |
| `shell.editor.surface.model.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.editor.surface.model.refresh` | `data-testid="shell.editor.surface.model.refresh"` |
| `shell.editor.surface.model.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.editor.surface.model.filter.local` | `data-testid="shell.editor.surface.model.search"` |
| `shell.editor.surface.model.list` | Editor Surface Model list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.editor.surface.model.select` | `data-testid="shell.editor.surface.model.list"; role="tree" or role="table"` |
| `shell.editor.surface.model.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.editor.surface.model.apply` | `data-testid="shell.editor.surface.model.primary"` |
| `shell.editor.surface.model.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.editor.surface.model.select` | `data-testid="shell.editor.surface.model.details"` |
| `shell.editor.surface.model.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.editor.surface.model.cancel` | `data-testid="shell.editor.surface.model.cancel"` |
| `shell.editor.surface.model.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.editor.surface.model.submit` | `data-testid="shell.editor.surface.model.submit"` |
| `shell.editor.surface.model.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.editor.surface.model.error"; role="alert"` |
| `shell.editor.surface.model.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.editor.surface.model.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.editor.surface.model.open` | ActivityBar/Explorer/menu selection | `EditorSurfaceModelContribution.open` | `local shell selection` | `none` | `EditorSurfaceModelViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.editor.surface.model.refresh` | Refresh button or initial load | `EditorSurfaceModelApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `EditorSurfaceModelView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.editor.surface.model.validate` | Field blur, form submit, or explicit validate command | `EditorSurfaceModelApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `EditorSurfaceModelCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.editor.surface.model.apply` | Primary action / Apply / Save / Compile | `EditorSurfaceModelApi.apply` | `POST SemanticShell command runtime service` | `EditorSurfaceModelCommandInput` | `EditorSurfaceModelCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.editor.surface.model.cancel` | Cancel button or Escape | `EditorSurfaceModelDialog.cancel` | `local UI-only` | `none` | `EditorSurfaceModelViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-201-001: Editor Surface Model has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-201-002: Missing items `IR-03, IR-04, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-201-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-201-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md` plus row `IRT-201` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-201`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/graph-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/node-selection-contract` | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/ui-binding-contract` | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/code-editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/requirements]] | requirements input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/schemas/editor-surface-binding.schema.json]] | schema input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.invalid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/examples/generated-surface.valid.json]] | fixture/example input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/requirements]] | requirements input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/schemas/node-class.schema.json]] | schema input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/schemas/selection-envelope.schema.json]] | schema input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/node-class.invalid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/node-class.valid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/selection-envelope.invalid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/examples/selection-envelope.valid.json]] | fixture/example input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/contract-tests]] | contract test input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/traceability-tests]] | contract test input for `SemanticShell/node-selection-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements]] | requirements input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/schemas/ui-binding.schema.json]] | schema input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.invalid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.valid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/traceability-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/requirements]] | requirements input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]] | schema input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/invalid-product-owned-host.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/valid-sql-code-editor-binding.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/executable-checks]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-201-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/editor-surface-contract/surface-host-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/node-selection-contract/selection-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-007 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-008 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-009 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-201-010 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
