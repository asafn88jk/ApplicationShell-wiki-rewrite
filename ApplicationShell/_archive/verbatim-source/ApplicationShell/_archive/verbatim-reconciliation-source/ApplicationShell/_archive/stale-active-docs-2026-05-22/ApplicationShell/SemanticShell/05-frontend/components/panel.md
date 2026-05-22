---
id: component-panel
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - AppShell renders in browser
---

# Panel

`Panel` is the bottom shell component for activity-contributed output and feedback that should not occupy the primary editor.

## Shows

Panel content is tabbed. Tabs are contributed explicitly by the active activity.

Typical tab roles:

- validation issues;
- command results;
- logs;
- progress for non-blocking operations;
- diagnostics;
- query/output results when an activity routes them here.

## Panel tab contribution

```ts
type PanelTabContribution = {
  id: string
  activityId: string
  label: string
  icon?: string
  role: 'problems' | 'output' | 'progress' | 'results' | 'logs' | 'custom'
  initialVisible?: boolean
}

type PanelLayoutContribution = {
  activityId: string
  initialHeight?: number
  initiallyOpen?: boolean
}
```

## Behavior

- Hidden when the active activity contributes no panel tabs.
- Uses the activity's initial height when supplied.
- Vertically resizable.
- Can be hidden/shown by clicking the panel toggle icon when tabs exist.
- Does not lose primary or secondary selection when collapsed.

## OperationDialog relationship

Use [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|OperationDialog]] when an operation must block conflicting UI interaction while running.

Use Panel when output should remain available without blocking the user.

## Rules

- Panel is not a primary object editor.
- Panel does not contain the activity explorer.
- Panel content comes from explicit activity tab contributions.
- Command runtime may focus Panel after preview/apply.

## Purpose

Define the UI behavior for Panel.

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
Task row: `IRT-242`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.panel.open` | ActivityBar/Explorer/menu selection | `PanelContribution.open` | `local shell selection` | `none` | `PanelViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.panel.refresh` | Refresh button or initial load | `PanelApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `PanelView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.panel.validate` | Field blur, form submit, or explicit validate command | `PanelApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `PanelCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.panel.apply` | Primary action / Apply / Save / Compile | `PanelApi.apply` | `POST SemanticShell command runtime service` | `PanelCommandInput` | `PanelCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.panel.cancel` | Cancel button or Escape | `PanelDialog.cancel` | `local UI-only` | `none` | `PanelViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/panel.md` plus row `IRT-242` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-242`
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
| GF-IRT-242-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-242-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `Panel`.
- Purpose: bottom shell component for activity-contributed output and feedback that should not occupy the primary editor.
- Owner: `SemanticShell`.
- Boundary: not a primary object editor, not the activity explorer, and not a blocking operation dialog.

### Reachability and shell placement

- Bottom region inside `AppShell`, below the main explorer/editor/secondary region.
- Visible only when the active activity contributes panel tabs or command runtime focuses Panel with a contributed tab.
- Used for persistent non-blocking output, diagnostics, logs, progress, validation issues, and results.

### Wireframe

```text
┌──────────────────────── Panel ────────────────────────┐
│ resize handle                                          │
│ [Problems] [Output] [Logs] [Results]          [Hide]   │
├────────────────────────────────────────────────────────┤
│ Active tab content from declared contribution           │
└────────────────────────────────────────────────────────┘
```

### Visual anatomy

- Top resize handle separates Panel from main work area.
- Tab strip renders contributed tabs for the active activity.
- Toolbar/toggle area lets the user hide/show Panel when tabs exist.
- Content area hosts active tab contribution.
- Panel keeps primary and secondary selection state when collapsed.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `panel.toggle` | Show or hide panel | Toggle button | Panel/collapse icon | Panel tab strip or shell frame edge | Toggles panel visibility without clearing selections or tab state. | Active activity contributes at least one panel tab. | Hidden or disabled when no panel tabs exist. | `shell.panel.toggle(activityId)`. | `Enter`/`Space` toggles. | `aria-expanded=<panel open>`; `aria-controls="panel.region"`; `data-testid="panel.toggle"` |
| `panel.resize-handle` | Resize panel | Resize handle/separator | N/A | Top edge of Panel | Vertically resizes Panel within shell layout constraints. | Panel is visible. | Hidden when Panel is collapsed. | `shell.layout.update({ panelHeight })`. | Arrow keys adjust size when focused if keyboard resize is implemented. | `role="separator"`; `aria-orientation="horizontal"`; `data-testid="panel.resize"` |
| `panel.tab-list` | Panel tabs | Tab list | Optional tab icons | Panel header | Contains contributed panel tabs for active activity. | Panel has tabs. | Hidden when no tabs exist. | Panel tab contribution registry. | Arrow keys move between tabs; `Home`/`End` jump. | `role="tablist"`; `aria-label="Panel"`; `data-testid="panel.tabs"` |
| `panel.tab` | Tab label | Tab | Optional `PanelTabContribution.icon` | Panel tab strip | Selects active panel tab. | Tab contribution is visible for active activity. | Disabled when contribution predicate disables it; reason shown if provided by command/registry. | `shell.panel.selectTab(tabId)`. | `Enter`/`Space` selects focused tab. | `role="tab"`; `aria-selected`; `aria-controls="panel.tabpanel.<tabId>"`; `data-testid="panel.tab.<tabId>"` |
| `panel.command-bar` | Panel commands | CommandBar placement host | Command icons from registry | Panel toolbar | Renders panel-scoped commands. | Active tab or activity contributes panel commands. | Hidden when no commands are declared. | `CommandBar` with placement `panel.toolbar`. | Delegated to `CommandBar`. | `data-testid="panel.command-bar"` |
| `panel.content` | Active panel content | Tab panel region | N/A | Panel body | Hosts active contributed tab content. | Active panel tab exists. | Empty state when tab has no content yet. | Panel tab content contribution. | Delegated to active tab content. | `role="tabpanel"`; `data-testid="panel.content.<tabId>"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `panel.tabs` | Tab item | `PanelTabContribution.label` | Optional `PanelTabContribution.icon` | Active activity panel tab contributions | Tab with role-specific content region | Contribution order; no user filtering | Selects active panel tab | Panel hidden when no tabs exist |


### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `panel.direct-overlay-menu-popover` | N/A | N/A | N/A | N/A | N/A — Panel delegates menus and dialogs to ContextMenuHost or OverlayHost | N/A — Panel has no owned overlay/menu/popover |


N/A — `Panel` does not own dialogs, menus, or popovers. Panel item context menus, command payload forms, and confirmations are delegated to `ContextMenuHost` and `OverlayHost`; blocking progress belongs to `OperationDialog`.

### State ownership

- Owns panel open/collapsed state, active tab id, panel height, resize interaction state, and local tab focus.
- Reads active activity and its panel tab/layout contributions.
- Writes panel visibility, selected tab, height, and command focus requests.
- Does not own product output data; tab contributions and command results own their content models.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `shell.panel.toggle` | Toggle button | Activity id and desired open state. | Shell panel layout state. | Panel opens/collapses without losing selections. | No-op when no panel tabs exist. |
| `shell.panel.selectTab` | Tab activation | Tab id. | Shell panel state. | Active tab content renders. | Fallback to first visible tab if tab id becomes invalid. |
| `shell.layout.update(panelHeight)` | Resize handle drag/keyboard resize | New panel height. | Shell layout state. | Panel height updates within constraints. | Invalid size rejected and previous height retained. |
| `commandRegistry.execute` | Panel toolbar command | Command id, active activity, active tab context. | Command runtime. | Output/result updates Panel or declared target. | Error visible in Panel, owning surface, or OperationDialog as declared. |
| `shell.panel.focus` | Command result requests Panel focus | Optional tab id and reason. | Shell panel state. | Panel opens and selected tab receives focus. | If tab missing, show safe empty/unsupported state. |

### Validation and security

- Panel tab ids must be unique per activity.
- Tab roles must be one of `problems`, `output`, `progress`, `results`, `logs`, or `custom`.
- Panel content is contribution-owned but must render through shell primitives/adapters, not a second shell.
- Logs/output shown in Panel must not expose secrets unless explicitly safe under product policy.
- Panel collapse/toggle cannot discard command results unless the owning tab contribution explicitly clears them.

### Accessibility

- Tab strip follows tablist/tab/tabpanel semantics.
- Toggle announces expanded/collapsed state.
- Resize handle is keyboard reachable when implemented and announces orientation/value.
- Panel content changes should not steal focus unless a command explicitly requests Panel focus.
- Non-blocking output uses status/log semantics appropriate to tab role.

### Design tokens and styling

- Use shell panel background, border, resize handle, tab selected/hover, toolbar, focus ring, output/log typography, diagnostics severity, and collapsed-state tokens.
- Panel height follows layout tokens and activity `initialHeight` constraints when supplied.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].
- Generated files: no Panel-specific generated file is declared here. Theme generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] Panel is hidden when no active activity tabs exist.
- [ ] When tabs exist, Panel can open, collapse, resize, and switch tabs without losing primary or secondary selection.
- [ ] Tab content comes only from explicit active activity contributions.
- [ ] Command runtime may focus Panel after preview/apply without blocking the user.
- [ ] Blocking operations are not rendered as Panel replacements; they use OperationDialog.

### Verification steps

1. Render activities with no panel tabs, one tab, and multiple tabs.
2. Verify toggle, resize, tab switching, and focus behavior by keyboard and pointer.
3. Verify command result focus opens the correct tab without clearing selections.
4. Verify tab content empty/error/output states remain contained in Panel.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
