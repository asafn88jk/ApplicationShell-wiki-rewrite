---
id: component-explorer-pane
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - AppShell renders in browser
---

# ExplorerPane

`ExplorerPane` renders the active activity hierarchy.

Explorer is the center of gravity for the workbench.

## Shows

- one tree for the active activity
- manageable or displayable domain items and domain containers
- nodes may support create/update/delete, or may be read-only display items
- selected explorer node
- node icons and labels
- node status badges when they help selection
- context menu actions from declared commands

## Emits

```ts
type ExplorerPaneEvent =
  | { type: 'primary-selection.changed'; selection: PrimarySelection }
  | { type: 'command.requested'; commandId: string; selection: PrimarySelection }
```

## Rules

- ExplorerPane shows manageable/displayable items only.
- Settings do not appear here.
- Runtime status, diagnostics, and logs do not appear here unless they are real domain objects.
- Inputs that are just properties of a node remain in that node's editor or secondary content.
- Right-click menu uses ContextMenuHost and declared commands.

## Purpose

Define the UI behavior for ExplorerPane.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-components]]
- [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]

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

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-239`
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
| `shell.explorer.pane.open` | ExplorerPane | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.explorer.pane.open` | `data-testid="shell.explorer.pane.open"; aria-label="Open ExplorerPane"` |
| `shell.explorer.pane.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.explorer.pane.refresh` | `data-testid="shell.explorer.pane.refresh"` |
| `shell.explorer.pane.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.explorer.pane.filter.local` | `data-testid="shell.explorer.pane.search"` |
| `shell.explorer.pane.list` | ExplorerPane list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.explorer.pane.select` | `data-testid="shell.explorer.pane.list"; role="tree" or role="table"` |
| `shell.explorer.pane.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.explorer.pane.apply` | `data-testid="shell.explorer.pane.primary"` |
| `shell.explorer.pane.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.explorer.pane.select` | `data-testid="shell.explorer.pane.details"` |
| `shell.explorer.pane.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.explorer.pane.cancel` | `data-testid="shell.explorer.pane.cancel"` |
| `shell.explorer.pane.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.explorer.pane.submit` | `data-testid="shell.explorer.pane.submit"` |
| `shell.explorer.pane.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.explorer.pane.error"; role="alert"` |
| `shell.explorer.pane.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.explorer.pane.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.explorer.pane.open` | ActivityBar/Explorer/menu selection | `ExplorerPaneContribution.open` | `local shell selection` | `none` | `ExplorerPaneViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.explorer.pane.refresh` | Refresh button or initial load | `ExplorerPaneApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ExplorerPaneView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.explorer.pane.validate` | Field blur, form submit, or explicit validate command | `ExplorerPaneApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ExplorerPaneCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.explorer.pane.apply` | Primary action / Apply / Save / Compile | `ExplorerPaneApi.apply` | `POST SemanticShell command runtime service` | `ExplorerPaneCommandInput` | `ExplorerPaneCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.explorer.pane.cancel` | Cancel button or Escape | `ExplorerPaneDialog.cancel` | `local UI-only` | `none` | `ExplorerPaneViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/explorer-pane.md` plus row `IRT-239` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-239`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/requirements]] | requirements input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/surface-theme-context.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/theme-state.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.invalid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.valid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/contract-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/executable-checks]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/traceability-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-239-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-239-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `ExplorerPane`.
- Purpose: render the active activity hierarchy and emit primary selection or command requests.
- Owner: `SemanticShell`.
- Boundary: shows manageable/displayable domain items and containers for the active activity only; settings, runtime logs, diagnostics, and property forms belong elsewhere unless modeled as real domain objects.

### Reachability and shell placement

- Left main pane inside `AppShell`, between `ActivityBar` and `EditorArea`.
- Content changes when `ActivityBar` changes the active activity.
- Primary selection emitted here drives `EditorArea`; context actions route through `ContextMenuHost` and command runtime.

### Wireframe

```text
┌──── ExplorerPane ────┐
│ Header: Activity     │
│ Toolbar commands     │
├──────────────────────┤
│ ▾ Container          │
│   • Selected node    │
│   ▸ Collapsed node   │
│   • Read-only item   │
└──────────────────────┘
```

### Visual anatomy

- Header identifies active activity or explorer root.
- Optional explorer toolbar hosts declared commands for `explorer.toolbar`.
- Tree body renders node icons, labels, selected node state, expandable containers, and useful status badges.
- Context menu actions are resolved by `ContextMenuHost`; no inline command definitions.
- Empty and loading states occupy the tree body.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `explorer-pane.toolbar` | Explorer commands | CommandBar placement host | Command icons from registry | ExplorerPane header | Renders active-activity commands for explorer context. | Active activity contributes explorer commands. | Hidden when no commands are declared. | `CommandBar` with placement `explorer.toolbar`. | Delegated to `CommandBar`. | `data-testid="explorer-pane.toolbar"` |
| `explorer-pane.tree` | Activity hierarchy | Tree | N/A | ExplorerPane body | Displays root containers and items for active activity. | Active activity has a loaded hierarchy. | Loading, empty, or unsupported state when not available. | Activity explorer data provider. | Arrow keys navigate tree; `Home`/`End` jump; typeahead MAY be supported if implemented consistently. | `role="tree"`; `aria-label=<active activity label>`; `data-testid="explorer-pane.tree"` |
| `explorer-pane.node` | Node label | Tree item | Node icon from contribution | Explorer tree | Selects node and emits `primary-selection.changed`. | Node is selectable/displayable. | Disabled/read-only nodes may display but not trigger mutating commands. | `shell.selection.setPrimary(selection)`. | `Enter` selects; `ArrowRight` expands or moves into children; `ArrowLeft` collapses or moves to parent; context-menu key opens menu. | `role="treeitem"`; `aria-selected` for current node; `aria-expanded` for containers; `data-testid="explorer-pane.node.<nodeId>"` |
| `explorer-pane.expand-toggle` | Expand or collapse | Tree disclosure control | Chevron | Beside container node | Expands or collapses container children. | Node has children or can load children. | Hidden for leaf nodes. | Local explorer expansion state; may call explorer child loader. | `ArrowRight` expands; `ArrowLeft` collapses. | Reflected by treeitem `aria-expanded`; `data-testid="explorer-pane.expand.<nodeId>"` |
| `explorer-pane.context-menu-trigger` | Node actions | Context-menu invocation | Optional overflow icon | Node row or keyboard source | Opens `ContextMenuHost` for selected/focused node. | Node has visible context commands. | No menu opens when no commands apply. | `contextMenu.resolve('explorer node', selection)`. | Context-menu key or `Shift+F10`; overflow button `Enter`/`Space`. | `aria-haspopup="menu"` when rendered as button; `data-testid="explorer-pane.context.<nodeId>"` |
| `explorer-pane.empty` | Empty explorer | Empty state | N/A | Explorer body | Shows clear empty state for active activity with no nodes. | Activity hierarchy loaded with no rows. | Hidden when nodes exist. | N/A display state. | N/A unless a declared command is provided through toolbar. | `role="status"`; `data-testid="explorer-pane.empty"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `explorer-pane.tree` | Tree node | Node label | Node icon from contribution | Active activity hierarchy provider | Tree item with selected, expanded, read-only, and badge state | Activity provider order; optional provider filtering only when declared | Selects primary selection; expands containers; opens context menu | Empty explorer message when loaded hierarchy has no nodes |


### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `explorer-pane.node-context-menu` | Right-click, context-menu key, `Shift+F10`, or overflow on node | Node actions | Declared explorer node commands | First enabled menu item | Closes by context menu policy | `ContextMenuHost` and `commandRegistry.execute` |
| `explorer-pane.command-payload` | Explorer command requiring payload | Command payload label | Declared payload fields, submit, cancel | First invalid field or first field | Submit executes; cancel returns focus to source | `OverlayHost` and `commandRegistry.execute` |
| `explorer-pane.destructive-confirm` | Destructive command requiring confirmation | Confirm action | Confirm and cancel | Cancel or least destructive action | Confirm executes; cancel returns focus without mutation | `OverlayHost` and command runtime |


### State ownership

- Owns local expansion, hover, focus, and transient loading presentation for the active hierarchy.
- Reads active activity, primary selection, explorer root, command visibility, and shell blocking state.
- Writes primary selection changes and command/menu requests.
- Does not own product domain persistence; create/update/delete actions run through declared commands.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `activityExplorer.loadRoot` | Active activity change | `activityId` | Activity explorer provider. | Tree root renders or empty state appears. | Explorer error state; previous activity state not corrupted. |
| `activityExplorer.loadChildren` | Expand lazy container | Node id and activity context. | Activity explorer provider or backend API. | Children render under container. | Node-level load error remains visible. |
| `shell.selection.setPrimary` | Node selection | `PrimarySelection` | Shell selection store. | `EditorArea` resolves active surface; secondary selection clears. | Unsupported selection state shown without crash. |
| `contextMenu.resolve` | Node context invocation | Node selection and explorer placement. | `ContextMenuHost` and command registry. | Menu opens with declared commands. | No-op when none apply. |
| `commandRegistry.execute` | Explorer toolbar/context command | Command id and primary selection. | Command runtime. | Tree/editor/panel refresh according to command result. | Failure visible in explorer, Panel, or OperationDialog. |

### Validation and security

- Node ids and activity ids must be stable and unique within active activity hierarchy.
- Node labels and badges render as text/known icon/status tokens, not HTML.
- Read-only/display-only nodes cannot expose mutating commands unless command authorization enables them.
- Destructive actions require declared command validation/confirmation; ExplorerPane does not delete directly.
- Permission failures hide or disable unauthorized nodes/actions without revealing protected content.

### Accessibility

- Use tree and treeitem semantics with selected and expanded state.
- Keyboard navigation follows expected tree behavior.
- Context menu is keyboard reachable from focused node.
- Selection state is not communicated by color alone.
- Empty/loading/error states use status or alert semantics according to state severity.

### Design tokens and styling

- Use shell pane background, border, header, tree indentation, row height, selected row, hover row, badge, icon, focus ring, and resize tokens from the theme contract.
- Do not introduce product-specific explorer colors outside declared semantic badges.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].
- Generated files: no ExplorerPane-specific generated file is declared here. Theme generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] Active activity hierarchy renders as a tree with selectable nodes and expandable containers.
- [ ] Selecting a node updates primary selection and drives `EditorArea`.
- [ ] Settings, logs, diagnostics, and property forms do not appear as explorer content unless modeled as real domain objects.
- [ ] Context actions resolve through `ContextMenuHost` and command runtime.
- [ ] Loading, empty, read-only, disabled, and failure states are visible and non-crashing.

### Verification steps

1. Render explorer for activities with empty, shallow, and nested hierarchies.
2. Verify tree keyboard navigation, selection, expansion, and accessible state.
3. Verify node context menus show only declared commands and execute through command runtime.
4. Verify activity changes replace explorer root and clear secondary selection via shell state.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
