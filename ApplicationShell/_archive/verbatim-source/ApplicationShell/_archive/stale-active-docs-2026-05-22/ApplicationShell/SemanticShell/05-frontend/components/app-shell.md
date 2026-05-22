---
id: component-app-shell
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
testingDeps:
  - AppShell renders in browser
---

# AppShell

`AppShell` is the root SemanticShell component.

## Owns

- shell layout grid
- theme provider
- activity registry access
- surface host registry access
- command registry access
- primary selection state
- secondary selection state
- panel visibility state
- overlay stack
- status/toast host

## Does not own

- product domain data
- product command behavior
- product-specific editor panes

## Inputs

```ts
type AppShellProps = {
  productId: string
  contributions: WorkbenchContribution[]
  initialActivityId?: string
}
```

## Rendering

```text
AppShell
  TopBar
  ActivityBar
  ExplorerPane
  EditorArea
  SecondarySideBar
  Panel
  OverlayHost
```

## Rules

- AppShell initializes registries before first render.
- Duplicate ids fail startup before UI interaction.
- AppShell never imports product feature components except through contribution registration.

## Purpose

Define the UI behavior for AppShell.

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
Task row: `IRT-235`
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
| `shell.app.shell.open` | AppShell | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.app.shell.open` | `data-testid="shell.app.shell.open"; aria-label="Open AppShell"` |
| `shell.app.shell.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.app.shell.refresh` | `data-testid="shell.app.shell.refresh"` |
| `shell.app.shell.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.app.shell.filter.local` | `data-testid="shell.app.shell.search"` |
| `shell.app.shell.list` | AppShell list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.app.shell.select` | `data-testid="shell.app.shell.list"; role="tree" or role="table"` |
| `shell.app.shell.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.app.shell.apply` | `data-testid="shell.app.shell.primary"` |
| `shell.app.shell.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.app.shell.select` | `data-testid="shell.app.shell.details"` |
| `shell.app.shell.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.app.shell.cancel` | `data-testid="shell.app.shell.cancel"` |
| `shell.app.shell.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.app.shell.submit` | `data-testid="shell.app.shell.submit"` |
| `shell.app.shell.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.app.shell.error"; role="alert"` |
| `shell.app.shell.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.app.shell.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.app.shell.open` | ActivityBar/Explorer/menu selection | `AppShellContribution.open` | `local shell selection` | `none` | `AppShellViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.app.shell.refresh` | Refresh button or initial load | `AppShellApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `AppShellView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.app.shell.validate` | Field blur, form submit, or explicit validate command | `AppShellApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `AppShellCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.app.shell.apply` | Primary action / Apply / Save / Compile | `AppShellApi.apply` | `POST SemanticShell command runtime service` | `AppShellCommandInput` | `AppShellCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.app.shell.cancel` | Cancel button or Escape | `AppShellDialog.cancel` | `local UI-only` | `none` | `AppShellViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/app-shell.md` plus row `IRT-235` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-235`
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
| GF-IRT-235-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-235-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `AppShell`.
- Purpose: root SemanticShell workbench container that composes shell regions, initializes registries, and owns shell-level state.
- Owner: `SemanticShell`.
- Boundary: owns layout, theme provider, registries, selections, panel visibility, overlay stack, and status/toast host; does not own product domain data, product command behavior, or product-specific editor panes.

### Reachability and shell placement

- `AppShell` is the root UI component mounted by the host product for a `productId`.
- It renders the canonical shell frame: `TopBar`, `ActivityBar`, `ExplorerPane`, `EditorArea`, `SecondarySideBar`, `Panel`, and `OverlayHost`.
- All product UI enters through `WorkbenchContribution` registration and shell contracts.

### Wireframe

```text
┌──────────────────────── TopBar ────────────────────────┐
├─ActivityBar─┬─ExplorerPane─┬────── EditorArea ──────┬─SecondarySideBar─┤
│             │              │                         │                  │
│             │              │                         │                  │
├─────────────┴──────────────┴──────── Panel ─────────┴──────────────────┤
│ OverlayHost floats above all regions when open                           │
└──────────────────────────────────────────────────────────────────────────┘
```

### Visual anatomy

- Theme provider wraps all shell regions.
- Layout grid reserves fixed or resizable regions according to shell layout state.
- `TopBar` spans the top.
- `ActivityBar` anchors the left rail.
- `ExplorerPane`, `EditorArea`, and `SecondarySideBar` form the main work area.
- `Panel` occupies the bottom region when visible.
- `OverlayHost` renders above the frame and owns modal layering.
- Status/toast host appears in the shell-level notification layer without replacing `Panel` or `OperationDialog`.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `app-shell.root` | Application shell | Root application container | N/A | Root mount | Initializes theme, registries, shell store, and child regions before first interactive render. | `productId` and contribution set are valid. | Startup fails before interaction when duplicate ids or invalid required registrations are detected. | `AppShellProps` initialization. | N/A container; child regions own interactive focus. | `role="application"` only if required by implementation; otherwise landmarks in child regions; `data-testid="app-shell.root"` |
| `app-shell.main-layout` | Shell layout | Grid container | N/A | Inside root | Places `ActivityBar`, `ExplorerPane`, `EditorArea`, `SecondarySideBar`, and `Panel`; applies layout visibility and resize state. | Shell initialization succeeded. | Not rendered when startup validation fails. | Local shell layout store. | N/A container. | `data-testid="app-shell.layout"` |
| `app-shell.status-toast` | Status notification | Toast/status host | N/A | Shell notification layer | Shows transient non-blocking shell feedback requested by commands or surfaces. | Shell is mounted. | Hidden when there are no notifications. | `shell.toast.show`, `shell.toast.dismiss`. | `Escape` may dismiss focused toast; toast action buttons follow normal button keyboard behavior. | `role="status"` for passive messages or `role="alert"` for urgent errors; `data-testid="app-shell.toast-host"` |
| `app-shell.startup-error` | Startup error | Blocking error state | N/A | Root instead of normal layout | Displays duplicate id, missing registry, or startup contract failure before product interaction begins. | Startup validation fails. | Hidden when startup validation succeeds. | Local startup validation. | First actionable error control receives focus if present. | `role="alert"`; `data-testid="app-shell.startup-error"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `app-shell.direct-table-list-tree` | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A — AppShell hosts child regions and does not render product data tables, trees, or lists directly |


N/A — `AppShell` does not render product tables, trees, or lists directly. It hosts child components that own their own manifests, including `ActivityBar`, `ExplorerPane`, `Panel`, and `SecondarySideBar`.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `app-shell.overlay-stack` | Child shell actions or command runtime requests | Overlay title from descriptor | Settings, confirmation, payload, operation, login, error, or escaping popover content | First meaningful control in top overlay | Managed by `OverlayHost` with focus return | `shell.overlay.push/pop` |
| `app-shell.toast-host` | Command or surface notification request | Notification text | Optional dismiss/action controls | N/A unless toast action receives focus | Auto-dismiss or explicit dismiss by notification policy | `shell.toast.show/dismiss` |


### State ownership

- Owns shell store: active activity, primary selection, secondary selection, layout, panel visibility, overlay stack, theme context, and notifications.
- Owns registry initialization access for activities, surface hosts, and commands.
- Reads contribution metadata from `AppShellProps`.
- Does not own backend saved data or product command implementations.
- Child components may own local focus, hover, draft, and resize details but write shared state through shell actions.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `AppShell.init` | Component mount | `productId`, `contributions`, optional `initialActivityId` | SemanticShell registry and shell-store initialization. | Registries are ready, initial activity is selected, child regions render. | Startup error state; no partial interactive shell. |
| `shell.selection.setPrimary` | Explorer selection or initial activity load | `PrimarySelection` or empty state | Shell store. | `EditorArea` resolves surface and `SecondarySideBar` clears unless explicitly mapped. | Error UI if selection references unsupported contribution. |
| `shell.selection.setSecondary` | Editor surface event | `SecondarySelection` | Shell store. | `SecondarySideBar` opens or updates when content contribution exists. | Invalid secondary selection is ignored or shown as unsupported state. |
| `shell.layout.update` | Resize/toggle in child regions | Layout patch | Shell layout store. | Region dimensions or visibility update without losing selections. | Reject invalid dimensions and preserve previous layout. |
| `shell.overlay.push/pop` | Child overlay request | Overlay descriptor | Overlay stack owned by `OverlayHost`. | Requested overlay opens/closes with focus management. | Blocking shell error if overlay contract is invalid. |
| `shell.toast.show/dismiss` | Command or child feedback request | Notification descriptor | AppShell notification state. | Non-blocking message appears or is dismissed. | Invalid notification is ignored and logged through shell diagnostics. |

### Validation and security

- Validate duplicate activity ids, command ids, surface ids, panel tab ids, and overlay ids before first interaction.
- Contributions are configuration and adapters; `AppShell` must not import product feature components except through registered boundaries.
- Backend-changing behavior must flow through command runtime or typed backend APIs, never through shell layout actions.
- Overlay and toast content renders as safe text or approved shell UI, not arbitrary injected HTML.
- Permission failures render forbidden/empty states without running destructive behavior.

### Accessibility

- Provide stable landmarks or labelled regions through child components: top bar, activity navigation, explorer navigation, main editor, complementary secondary region, bottom panel, and overlay layer.
- Maintain predictable focus order from top/global controls to left navigation, explorer, editor, secondary region, panel, then modal overlays when active.
- Modal overlays trap focus; closing restores focus to the opener.
- Startup errors use `role="alert"` and are visible without relying only on toast.

### Design tokens and styling

- Applies global theme tokens from [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]: background, foreground, surface, border, focus ring, spacing, typography, elevation, overlay scrim, and resize handle tokens.
- Child components may use only shell or product-provided semantic tokens; `AppShell` must not hard-code product-specific colors.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]] and [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].
- Generated files: no `AppShell`-specific generated file is declared here. Theme contract generated declarations may be consumed only through the generated-file policy already recorded in this spec file.
- Child component dependencies remain owned by their component specs.

### Acceptance criteria

- [ ] `AppShell` initializes all registries before first interactive render.
- [ ] Duplicate ids fail startup with a visible error instead of a partially interactive shell.
- [ ] The canonical shell regions render in the documented structure.
- [ ] Product UI is reachable only through declared contributions and contracts.
- [ ] Shell selection, layout, panel, overlay, and notification state update without corrupting product saved data.

### Verification steps

1. Mount `AppShell` with a valid contribution set and verify all canonical regions render.
2. Mount with duplicate ids and verify startup error appears before interaction.
3. Verify initial activity selection populates `ExplorerPane` and `EditorArea` through shell state.
4. Verify overlay and toast requests route to `OverlayHost` and status/toast host.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
