---
id: component-activity-bar
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - AppShell renders in browser
---

# ActivityBar

`ActivityBar` switches registered activities and exposes the shell settings entry point.

## Shows

- one icon item per registered activity;
- tooltip text for each activity label;
- selected activity marker;
- settings icon pinned to the bottom.

The ActivityBar is not a dashboard. It does not show cards, badge counts, labels beside icons, status summaries, or descriptive text blocks.

## Inputs

```ts
type ActivityBarItem = {
  activityId: string
  label: string
  icon: string
}
```

`label` is used for tooltip text and accessibility text.

## Behavior

Selecting an activity:

```text
set active activity
  -> load explorer root
  -> choose default primary selection or empty state
  -> EditorArea updates
  -> SecondarySideBar clears
```

Clicking the settings icon:

```text
ActivityBar settings icon
  -> OverlayHost
  -> SettingsSurface
  -> shell.settings.appearance tab selected by default
```

## Rules

- Product contributions register activities; ActivityBar renders them.
- ActivityBar activity items are icon-only with tooltip labels.
- ActivityBar does not show badge counts.
- ActivityBar does not contain status pages unless status is modeled as a real activity.
- Settings use the bottom settings icon and open through OverlayHost.

## Purpose

Define the UI behavior for ActivityBar.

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
Task row: `IRT-234`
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
| `shell.activity.bar.open` | ActivityBar | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.activity.bar.open` | `data-testid="shell.activity.bar.open"; aria-label="Open ActivityBar"` |
| `shell.activity.bar.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.activity.bar.refresh` | `data-testid="shell.activity.bar.refresh"` |
| `shell.activity.bar.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.activity.bar.filter.local` | `data-testid="shell.activity.bar.search"` |
| `shell.activity.bar.list` | ActivityBar list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.activity.bar.select` | `data-testid="shell.activity.bar.list"; role="tree" or role="table"` |
| `shell.activity.bar.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.activity.bar.apply` | `data-testid="shell.activity.bar.primary"` |
| `shell.activity.bar.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.activity.bar.select` | `data-testid="shell.activity.bar.details"` |
| `shell.activity.bar.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.activity.bar.cancel` | `data-testid="shell.activity.bar.cancel"` |
| `shell.activity.bar.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.activity.bar.submit` | `data-testid="shell.activity.bar.submit"` |
| `shell.activity.bar.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.activity.bar.error"; role="alert"` |
| `shell.activity.bar.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.activity.bar.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.activity.bar.open` | ActivityBar/Explorer/menu selection | `ActivityBarContribution.open` | `local shell selection` | `none` | `ActivityBarViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.activity.bar.refresh` | Refresh button or initial load | `ActivityBarApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ActivityBarView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.activity.bar.validate` | Field blur, form submit, or explicit validate command | `ActivityBarApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ActivityBarCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.activity.bar.apply` | Primary action / Apply / Save / Compile | `ActivityBarApi.apply` | `POST SemanticShell command runtime service` | `ActivityBarCommandInput` | `ActivityBarCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.activity.bar.cancel` | Cancel button or Escape | `ActivityBarDialog.cancel` | `local UI-only` | `none` | `ActivityBarViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/activity-bar.md` plus row `IRT-234` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-234`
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
| GF-IRT-234-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-234-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `ActivityBar`.
- Purpose: switch the active registered activity and expose the shell settings entry point.
- Owner: `SemanticShell`.
- Boundary: renders registered activity icons and the bottom settings icon only; it is not a dashboard, status area, badge counter, or object tree.

### Reachability and shell placement

- Reachable as the left activity rail inside `AppShell`, between `TopBar` height and the bottom shell edge.
- Sits before `ExplorerPane` in visual order and shell focus order.
- Activity selection drives `ExplorerPane`, `EditorArea`, and clears `SecondarySideBar` through shell state.
- Settings opens through `OverlayHost`; no settings pane is embedded in this component.

### Wireframe

```text
┌─ ActivityBar ─┐
│ ● Activity A  │  icon-only button, selected marker when active
│ ○ Activity B  │
│ ○ Activity C  │
│               │
│               │
│ ⚙ Settings    │  pinned bottom
└───────────────┘
```

### Visual anatomy

- Fixed-width vertical rail using theme surface and border tokens.
- Top stack: one icon-only button per visible `ActivityBarItem`.
- Selected marker: left or inline accent indicator tied to `activeActivityId`.
- Tooltip: activity `label` on hover/focus; accessible name always comes from `label`.
- Bottom stack: single settings icon button.
- No labels beside icons, cards, summaries, counters, or activity-specific custom panes.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `activity-bar.activity-item` | Activity label from contribution | Icon button in vertical list | `ActivityBarItem.icon` | Top activity stack | Sets active activity, loads explorer root, chooses default primary selection or empty state, refreshes `EditorArea`, clears `SecondarySideBar`. | Contribution is registered, visible, and shell session is ready. | Hidden when contribution is not visible; disabled when activity registration is invalid or shell is initializing. | Local shell action `shell.activity.select(activityId)`. | `Tab` focuses item; `Enter` or `Space` selects; arrow-key roving focus MAY move between activity items without changing selection until activation. | `role="button"`; `aria-label=<label>`; `aria-pressed` or `aria-current` when active; `data-testid="activity-bar.item.<activityId>"` |
| `activity-bar.selected-marker` | Selected activity marker | Non-interactive status indicator | N/A | Beside active activity item | Indicates current active activity. | Active activity exists. | Hidden when no active activity is selected. | N/A display state. | N/A not focusable. | `aria-hidden="true"`; covered by active item state; `data-testid="activity-bar.selected-marker"` |
| `activity-bar.settings` | Settings | Icon button | `settings` | Bottom pinned rail slot | Opens `OverlayHost` Settings Surface with `shell.settings.appearance` selected by default. | Shell session is ready. | Disabled while a blocking `OperationDialog` owns modal focus. | Local shell action `shell.overlay.open({ kind: 'settings', initialTab: 'shell.settings.appearance' })`. | `Tab` focuses; `Enter` or `Space` opens. | `aria-label="Settings"`; `data-testid="activity-bar.settings"` |
| `activity-bar.tooltip` | Activity tooltip | Tooltip | N/A | Anchored to focused or hovered activity item | Shows the activity `label`; never substitutes for the accessible name. | Activity item is hovered or keyboard focused. | Hidden when no item is hovered or focused. | N/A display state. | `Escape` dismisses tooltip without changing selection. | `role="tooltip"`; `data-testid="activity-bar.tooltip"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `activity-bar.activities` | Activity item | Activity contribution label | `ActivityBarItem.icon` | `ActivityBarItem[]` from activity registry | Icon-only button with tooltip/accessibility label | Registry order; no filtering in ActivityBar | Selects one active activity through `shell.activity.select(activityId)` | Empty rail with no activity buttons; settings remains when session permits |


### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `activity-bar.tooltip` | Hover or focus on activity item | Activity label | Read-only label text | N/A tooltip is not a focus target | Closes on blur, pointer leave, or `Escape` | N/A display state |
| `settings-surface` | Settings icon activation | Settings | `shell.settings.appearance` selected by default | First focusable settings control | Controlled by `OverlayHost`; focus returns to settings button | `shell.overlay.open({ kind: 'settings', initialTab: 'shell.settings.appearance' })` |


### State ownership

- Owns only hover/focus tooltip state and roving focus index.
- Reads `activeActivityId`, visible activities, shell readiness, and blocking overlay status from shell state.
- Writes only active activity selection and settings overlay requests through shell actions.
- Does not own product data, activity internals, explorer nodes, editor model state, or backend persistence.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `shell.activity.select` | Activity icon activation | `activityId` | Local shell store and registered activity loader. | Active activity changes; explorer root loads; default primary selection or empty state is established; secondary selection clears. | Keep previous activity when safe and show shell error/empty state instead of crashing. |
| `shell.overlay.open(settings)` | Settings icon activation | `{ kind: 'settings', initialTab: 'shell.settings.appearance' }` | `OverlayHost` shell overlay stack. | Settings Surface opens and receives focus. | If overlay host is unavailable, report shell error UI. |

### Validation and security

- Activity ids must be unique and registered before first render; duplicate-id startup failure belongs to `AppShell`.
- Icons and labels come from trusted contribution metadata; labels render as text, not HTML.
- Activity selection never directly mutates backend data.
- Permission/visibility predicates hide or disable activity buttons without exposing unauthorized activity content.

### Accessibility

- Use a navigable vertical list/toolbar pattern with icon buttons that have textual accessible names.
- Preserve visible focus indicators and selected state indication independent of color alone.
- Tooltip content is supplemental; screen readers rely on button labels.
- Settings button is reachable after activity items in tab order and returns focus after modal close.

### Design tokens and styling

- Use shell rail width, surface background, border, focus ring, icon foreground, muted foreground, selected accent, hover background, and disabled opacity tokens from the theme contract.
- Do not introduce product-specific colors or badge tokens in ActivityBar.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].
- Generated files: no ActivityBar-specific generated file is declared here. Theme contract generated declarations may be consumed only through the generated-file policy already recorded in this spec file.
- Settings dialog dependency is by shell overlay contract, not by direct embedding.

### Acceptance criteria

- [ ] Registered visible activities render as icon-only controls with tooltip and accessible label.
- [ ] Selecting an activity updates active activity, explorer root, editor area, and clears secondary selection.
- [ ] Settings is pinned at the bottom and opens through `OverlayHost` with Theme selected by default.
- [ ] No badges, labels beside icons, cards, or status summaries are rendered in the rail.
- [ ] Disabled/hidden states do not crash and expose a reason where a disabled control remains visible.

### Verification steps

1. Render `AppShell` with zero, one, and multiple activity contributions.
2. Verify icon-only activity buttons have `aria-label`, selected state, focus ring, and `data-testid` values.
3. Activate each activity by mouse and keyboard and verify `ExplorerPane`, `EditorArea`, and `SecondarySideBar` state transitions.
4. Activate Settings and verify `OverlayHost` opens the Settings Surface with Appearance selected and returns focus on close.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].

## Spec amendment — Settings Surface entry — 2026-05-21

The ActivityBar settings icon now opens [[ApplicationShell/SemanticShell/05-frontend/settings-modal|Settings Surface]], not a modal-only Theme tab implementation.

Required request:

```text
shell.overlay.open({ kind: 'settings', initialTab: 'shell.settings.appearance' })
```

Acceptance updates:

- [ ] Settings icon opens the tabbed Settings Surface through OverlayHost.
- [ ] Initial tab is `shell.settings.appearance` unless a valid remembered/contributed tab is requested.
- [ ] Focus returns to the ActivityBar settings icon after close.
- [ ] Settings tab contributions are registered through SettingsRegistry, not ActivityBar.
