---
id: component-top-bar
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - AppShell renders in browser
---

# TopBar

`TopBar` shows global shell context.

## Shows

- product/app label;
- active activity label;
- compact active operation status;
- global command entry when enabled;
- user/session affordance when product provides it;
- right-side contribution tray for compact status icons or short status labels.

Settings are not placed in TopBar. The settings entry is the bottom icon in [[ApplicationShell/SemanticShell/05-frontend/components/activity-bar|ActivityBar]].

## Commands

TopBar may show commands with placement:

```text
global.topbar
activity.topbar
```

## Contribution tray

The tray is for compact, non-interrupting status affordances declared by contributions.

Allowed tray items:

```ts
type TopBarTrayItem = {
  id: string
  label: string
  icon?: string
  shortText?: string
  commandId?: string
}
```

## Rules

- TopBar does not show activity object trees.
- TopBar does not own settings entry.
- TopBar status is compact; detailed output belongs in Panel.
- Tray items must be declared; no arbitrary custom pane content.

## Purpose

Define the UI behavior for TopBar.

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
Task row: `IRT-244`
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
| `shell.top.bar.open` | TopBar | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.top.bar.open` | `data-testid="shell.top.bar.open"; aria-label="Open TopBar"` |
| `shell.top.bar.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.top.bar.refresh` | `data-testid="shell.top.bar.refresh"` |
| `shell.top.bar.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.top.bar.filter.local` | `data-testid="shell.top.bar.search"` |
| `shell.top.bar.list` | TopBar list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.top.bar.select` | `data-testid="shell.top.bar.list"; role="tree" or role="table"` |
| `shell.top.bar.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.top.bar.apply` | `data-testid="shell.top.bar.primary"` |
| `shell.top.bar.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.top.bar.select` | `data-testid="shell.top.bar.details"` |
| `shell.top.bar.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.top.bar.cancel` | `data-testid="shell.top.bar.cancel"` |
| `shell.top.bar.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.top.bar.submit` | `data-testid="shell.top.bar.submit"` |
| `shell.top.bar.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.top.bar.error"; role="alert"` |
| `shell.top.bar.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.top.bar.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.top.bar.open` | ActivityBar/Explorer/menu selection | `TopBarContribution.open` | `local shell selection` | `none` | `TopBarViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.top.bar.refresh` | Refresh button or initial load | `TopBarApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `TopBarView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.top.bar.validate` | Field blur, form submit, or explicit validate command | `TopBarApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `TopBarCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.top.bar.apply` | Primary action / Apply / Save / Compile | `TopBarApi.apply` | `POST SemanticShell command runtime service` | `TopBarCommandInput` | `TopBarCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.top.bar.cancel` | Cancel button or Escape | `TopBarDialog.cancel` | `local UI-only` | `none` | `TopBarViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/top-bar.md` plus row `IRT-244` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-244`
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
| GF-IRT-244-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-244-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `TopBar`.
- Purpose: show global shell context, compact status, top-level commands, and declared tray affordances.
- Owner: `SemanticShell`.
- Boundary: does not own settings entry, activity object trees, detailed output, or arbitrary custom pane content.

### Reachability and shell placement

- Top horizontal shell region inside `AppShell`, spanning the full workbench width.
- Visible above `ActivityBar`, `ExplorerPane`, `EditorArea`, `SecondarySideBar`, and `Panel`.
- Settings remains in `ActivityBar`; detailed output belongs in `Panel`.

### Wireframe

```text
┌──────────────────────── TopBar ─────────────────────────┐
│ Product label | Active activity | CommandBar | Status | Tray | User │
└──────────────────────────────────────────────────────────┘
```

### Visual anatomy

- Left area: product/app label and active activity label.
- Middle or right area: `CommandBar` placements `global.topbar` and `activity.topbar` when enabled.
- Compact operation status: short non-interrupting status only.
- Right tray: declared `TopBarTrayItem` icons or short text.
- Optional user/session affordance when product provides it.
- No settings button and no object navigation tree.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `top-bar.product-label` | Product/app label | Read-only label | Optional product icon if provided by shell/product metadata | Left TopBar | Identifies current product/app. | Product metadata exists. | Shows fallback product id when friendly label absent. | N/A display state. | N/A not focusable. | `data-testid="top-bar.product-label"` |
| `top-bar.active-activity` | Active activity label | Read-only label | Optional activity icon | Left/center TopBar | Shows current active activity. | Active activity exists. | Empty/placeholder when no activity is selected. | N/A display state from shell active activity. | N/A not focusable. | `aria-live="polite"`; `data-testid="top-bar.active-activity"` |
| `top-bar.command-bar` | Top bar commands | CommandBar placement host | Command icons from registry | TopBar command area | Renders commands declared for `global.topbar` and `activity.topbar`. | Commands are declared and visible. | Hidden when no commands are declared. | `CommandBar` placements `global.topbar` and `activity.topbar`. | Delegated to `CommandBar`. | `data-testid="top-bar.command-bar"` |
| `top-bar.operation-status` | Operation status | Compact status button/label | Optional status icon/spinner | Right status area | Shows compact active operation status; may focus `Panel` or `OperationDialog` only if declared by operation result/status policy. | Active operation status exists. | Hidden when no active operation status exists. | `shell.operationStatus.focus` or N/A display state. | If interactive, `Enter`/`Space` activates. | `role="status"` when passive; button semantics when interactive; `data-testid="top-bar.operation-status"` |
| `top-bar.tray-item` | `TopBarTrayItem.label` | Tray button or read-only status item | Optional `TopBarTrayItem.icon` | Right contribution tray | Runs `commandId` when provided; otherwise displays compact status. | Tray item contribution is visible and command, when present, is enabled. | Disabled when command validation/visibility predicate disables it; reason should be exposed where useful. | `commandRegistry.execute(commandId)` or N/A display state. | Interactive item: `Enter`/`Space`; passive item not focusable unless it exposes details. | `aria-label=<label>`; `data-testid="top-bar.tray.<id>"` |
| `top-bar.user-session` | User/session | Button or menu trigger | Optional user/session icon | Far right when product provides it | Opens declared user/session affordance. | Product provides user/session contribution. | Hidden when product does not provide it or session policy forbids display. | Product/session shell contribution. | `Enter`/`Space` opens; `Escape` closes menu/popover. | `aria-haspopup="menu"` when menu opens; `data-testid="top-bar.user-session"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `top-bar.direct-table-list-tree` | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A — TopBar renders compact labels/actions/tray items, not product data tables, trees, or lists |


N/A — `TopBar` does not own tables, trees, or product lists. The contribution tray is a compact declared status/action row, not a product data list.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `top-bar.tray-tooltip` | Hover or focus on tray/status item | Tray label or status text | Read-only text | N/A tooltip is not a focus target | Closes on blur, pointer leave, or `Escape` | N/A display state |
| `top-bar.user-session-menu` | User/session affordance activation | User/session | Declared session actions | First session action | Closes on action, outside click, `Escape`, or policy change | Product/session shell contribution |
| `top-bar.command-payload` | TopBar command requiring payload | Command payload label | Declared payload fields, submit, cancel | First invalid field or first field | Submit executes; cancel returns focus | `OverlayHost` and `commandRegistry.execute` |


### State ownership

- Owns local hover/focus state for tray/status tooltips and any open user/session menu trigger state delegated by shell primitive.
- Reads product label, active activity label, compact operation status, command registry placements, tray contributions, and optional user/session contribution.
- Writes command requests, operation-status focus requests, and menu/overlay requests.
- Does not own settings, detailed output, activity object data, or backend saved data.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `commandRegistry.resolve(global.topbar/activity.topbar)` | TopBar render | Placement and shell context. | Command registry. | TopBar command buttons render through CommandBar. | Commands hidden or disabled with reason; TopBar remains stable. |
| `commandRegistry.execute(commandId)` | TopBar command or interactive tray item | Command id and shell context. | Command runtime. | Result routes to declared editor, Panel, toast, overlay, or status target. | Failure visible in owning surface, Panel, OperationDialog, or shell error UI. |
| `shell.operationStatus.focus` | Interactive operation status activation | Operation id/status target. | Shell operation status handler. | Focuses relevant OperationDialog or Panel output when declared. | No-op if operation target no longer exists. |
| `sessionContribution.open` | User/session affordance activation | Session contribution context. | Product/session shell contribution. | Menu/popover opens or session action runs as declared. | Session error shown through shell overlay or toast according to contribution. |

### Validation and security

- TopBar tray items must be declared with stable ids; arbitrary custom pane content is not allowed.
- Settings action must not be rendered here; settings entry remains in ActivityBar.
- User/session affordance appears only when product contribution provides it and session policy permits.
- Tray labels and short text render as safe text.
- Commands validate through command registry/runtime before execution.

### Accessibility

- TopBar has a labelled banner/header region.
- Product and active activity labels are available to assistive technology; activity label updates politely.
- Interactive tray and command items are keyboard reachable and expose accessible names.
- Passive status items do not add unnecessary tab stops unless they reveal details.
- User/session menus use menu semantics and return focus to the trigger.

### Design tokens and styling

- Use top bar height, background, foreground, border, typography, icon, command button, tray spacing, compact status, focus ring, hover, and disabled tokens from theme contract.
- Do not introduce settings-specific styling in TopBar.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].
- Generated files: no TopBar-specific generated file is declared here. Theme generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] TopBar renders product label, active activity label, compact operation status when present, declared topbar commands, optional user/session affordance, and declared tray items.
- [ ] Settings is not rendered in TopBar.
- [ ] Detailed output is routed to Panel, not expanded inside TopBar.
- [ ] Tray items are declared, compact, and either passive status or command-backed actions.
- [ ] Command and session failures use shell error/overlay/panel behavior without corrupting saved data.

### Verification steps

1. Render TopBar with no active activity, with active activity, with commands, with tray items, and with user/session contribution.
2. Verify settings does not appear in TopBar.
3. Verify command/tray keyboard activation and disabled reason behavior.
4. Verify compact operation status does not replace Panel or OperationDialog output.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].

## Spec amendment — admin User Management affordance — 2026-05-21

TopBar now owns the entrypoint for first-class SemanticShell User Management. This is the exception to the previous generic user/session affordance language: base user administration is shell-owned, not product-provided.

Required placement:

```text
TopBar far right utility cluster
  [Manage users icon]       admin only
  [current user/session]    if provided by host/product
```

The Settings entry remains in ActivityBar. User Management is opened from TopBar.

### Additional controls

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `topbar.userManagement.open` | Manage users | icon button | user/users | Far right TopBar utility cluster before/near session affordance | Opens shell User Management surface through OverlayHost. | Current principal has `shell.users.manage`. | Hidden for non-admin; disabled only during shell bootstrap or blocking overlay focus. | `shell.userManagement.open` / `shell.overlay.open({ kind: 'user-management' })` | Tab focuses; Enter/Space opens. | `aria-label="Manage users"`; `data-testid="topbar.userManagement.open"` |

### Behavioral rules

- Non-admin users do not see the manage-users icon.
- Forced command execution without `shell.users.manage` renders/returns forbidden and does not open destructive controls.
- Opening User Management does not change active activity or ExplorerPane selection.
- Closing User Management restores focus to `topbar.userManagement.open`.
- Product-specific user/access matrix tabs are registered through the shell user-management tab registry, not TopBar.

### Acceptance additions

- [ ] Admin TopBar shows `Manage users` icon on the right.
- [ ] Non-admin TopBar hides `Manage users` icon.
- [ ] Clicking the icon opens [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] through OverlayHost.
- [ ] Closing restores focus and leaves shell regions responsive.
