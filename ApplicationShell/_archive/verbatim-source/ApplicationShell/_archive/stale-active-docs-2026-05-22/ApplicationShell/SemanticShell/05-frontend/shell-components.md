---
id: shell-components
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md
testingDeps:
  - AppShell implemented
  - shell components render in browser
---

# Shell Components

SemanticShell owns reusable shell components. Product contributions configure them; they do not replace them.

## Component tree

```text
AppShell
  TopBar
    CommandBar(global)
    ContributionTray
  ActivityBar
    Activity icons
    Settings icon
  ExplorerPane
    ContextMenuHost
  EditorArea
    EditorSurfaceHost
    CommandBar(surface)
    ContextMenuHost
  SecondarySideBar
    Secondary content host
    CommandBar(secondary-selection)
  Panel
    Activity-contributed tabs
  OverlayHost
    SettingsModal
    Dialogs
    Command payload forms
    OperationDialog
```

## Component specs

| Component | Spec | Role |
|---|---|---|
| AppShell | [[ApplicationShell/SemanticShell/05-frontend/components/app-shell|app-shell]] | root layout and providers |
| TopBar | [[ApplicationShell/SemanticShell/05-frontend/components/top-bar|top-bar]] | app identity, global commands, compact status, contribution tray |
| ActivityBar | [[ApplicationShell/SemanticShell/05-frontend/components/activity-bar|activity-bar]] | icon-only activity switcher and settings entry |
| ExplorerPane | [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane|explorer-pane]] | active activity hierarchy |
| EditorArea | [[ApplicationShell/SemanticShell/05-frontend/components/editor-area|editor-area]] | active editor surface host |
| SecondarySideBar | [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar|secondary-side-bar]] | secondary content for active editor selection |
| Panel | [[ApplicationShell/SemanticShell/05-frontend/components/panel|panel]] | activity-contributed output, diagnostics, progress, results |
| OverlayHost | [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host|overlay-host]] | modal UI |
| OperationDialog | [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|operation-dialog]] | blocking command/operation progress |
| CommandBar | [[ApplicationShell/SemanticShell/05-frontend/components/command-bar|command-bar]] | declared commands as buttons/actions |
| ContextMenuHost | [[ApplicationShell/SemanticShell/05-frontend/components/context-menu-host|context-menu-host]] | declared commands as menus |

## Rules

- Shell components do not know product domain types.
- Shell components operate on activities, selections, surface bindings, commands, validation targets, and render adapters.
- Product contributions register definitions consumed by shell components.
- Renderer code does not write backend state directly.
- Shared visual controls use shadcn primitives through shell wrappers and shell theme CSS variables.
- Product contributions do not create new shell regions.

## UI binding and primitives

Shell components render UI bindings from [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract|UI Binding Contract]] using [[ApplicationShell/SemanticShell/05-frontend/ui-primitives|UI Primitives]].

Theme comes from [[ApplicationShell/SemanticShell/05-frontend/theme-system|Theme System]].

Curated primitive wrapper resource: [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern]].

## Purpose

Define the UI behavior for Shell Components.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-frame]]
- [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]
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
Task row: `IRT-253`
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
| `shell.shell.components.open` | Shell Components | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.shell.components.open` | `data-testid="shell.shell.components.open"; aria-label="Open Shell Components"` |
| `shell.shell.components.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.shell.components.refresh` | `data-testid="shell.shell.components.refresh"` |
| `shell.shell.components.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.shell.components.filter.local` | `data-testid="shell.shell.components.search"` |
| `shell.shell.components.list` | Shell Components list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.shell.components.select` | `data-testid="shell.shell.components.list"; role="tree" or role="table"` |
| `shell.shell.components.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.shell.components.apply` | `data-testid="shell.shell.components.primary"` |
| `shell.shell.components.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.shell.components.select` | `data-testid="shell.shell.components.details"` |
| `shell.shell.components.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.shell.components.cancel` | `data-testid="shell.shell.components.cancel"` |
| `shell.shell.components.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.shell.components.submit` | `data-testid="shell.shell.components.submit"` |
| `shell.shell.components.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.shell.components.error"; role="alert"` |
| `shell.shell.components.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.shell.components.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.shell.components.open` | ActivityBar/Explorer/menu selection | `ShellComponentsContribution.open` | `local shell selection` | `none` | `ShellComponentsViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.shell.components.refresh` | Refresh button or initial load | `ShellComponentsApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ShellComponentsView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.shell.components.validate` | Field blur, form submit, or explicit validate command | `ShellComponentsApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ShellComponentsCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.shell.components.apply` | Primary action / Apply / Save / Compile | `ShellComponentsApi.apply` | `POST SemanticShell command runtime service` | `ShellComponentsCommandInput` | `ShellComponentsCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.shell.components.cancel` | Cancel button or Escape | `ShellComponentsDialog.cancel` | `local UI-only` | `none` | `ShellComponentsViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/shell-components.md` plus row `IRT-253` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-253`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/ui-binding-contract` | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements]] | requirements input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/schemas/ui-binding.schema.json]] | schema input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.invalid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/examples/ui-binding.valid.json]] | fixture/example input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/traceability-tests]] | contract test input for `SemanticShell/ui-binding-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| GF-IRT-253-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-253-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/ui-binding-contract/ui-binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-253-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-253-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

| Field | Value |
|---|---|
| Component name | Shell Components |
| Component type | layout |
| Atomic Design level | system |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame]], [[ApplicationShell/SemanticShell/05-frontend/ui-binding]], [[ApplicationShell/SemanticShell/05-frontend/ui-primitives]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: shell-local component, no standalone product route. |
| ActivityBar | N/A unless a consuming activity exposes an entry. |
| ExplorerPane | N/A unless a consuming activity exposes a node. |
| EditorArea | EditorArea renders active surface host. |
| SecondarySideBar | Shows selection details only when this component or consuming surface publishes secondary selection. |
| Panel | Panel renders explicit contributed tabs. |
| OverlayHost/toast | OverlayHost renders settings, confirmations, command payload forms, operation dialogs, and errors. |
| Session prerequisite | Inherited from host product. |
| Permissions | Contribution visibility and command state determine hidden, disabled, or forbidden behavior. |
| Unauthenticated behavior | Host product handles auth before SemanticShell mounts. |
| Unauthorized behavior | Render forbidden/disabled state without executing commands. |

### Wireframe

```text
TopBar
ActivityBar | ExplorerPane | EditorArea | SecondarySideBar
                         Panel
OverlayHost above all regions
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| AppShell | root providers and frame | app label | mounted, error |
| Navigation | TopBar, ActivityBar, ExplorerPane | activity and node labels/icons | active, hidden, forbidden |
| Work area | EditorArea, SecondarySideBar, Panel | surface and panel labels | loading, empty, selected, collapsed |
| Overlay layer | OverlayHost | dialog/menu labels | open, closed, blocked |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| shell.activity.switch | Activity | icon button | contribution icon | ActivityBar | Selects activity. | contribution visible. | hidden or forbidden. | shell activity select event | Enter/Space | ActivityBar selector with `aria-label`. |
| shell.explorer.select | Explorer row | tree row | node icon | ExplorerPane | Selects primary node. | node selectable. | forbidden or loading. | shell selection event | Arrow keys, Enter | `data-testid="shell.tree.row"`, `data-node-id`. |
| shell.surface.command | Declared command | button/icon button | declared icon | CommandBar | Dispatches command. | command enabled. | command disabled reason. | UI binding command id | Enter/Space | `data-testid="shell.command.button"`, `data-command-id`. |
| shell.secondary.close | Close secondary | icon button | X | SecondarySideBar header | Closes secondary pane. | sidebar visible. | N/A. | local layout event | Enter/Space | `aria-label="Close secondary sidebar"`. |
| shell.panel.toggle | Toggle panel | button/tab | none | Panel header | Collapses or expands Panel. | panel tabs exist. | no panel tabs. | local panel layout event | Enter/Space | `aria-expanded`, `data-testid="shell.panel.tab"`. |
| shell.overlay.close | Close overlay | button | X | OverlayHost dialog | Closes overlay when allowed. | close policy allows. | blocked while running. | local overlay event | Escape when allowed | dialog wrapper ARIA. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| explorer-tree | activity node | contribution node label | contribution icon | contribution tree model | label text | tree filtering only when declared | compact 24px row, regular 28px | primary selection | empty tree guidance. |
| panel-tabs | panel tab | tab label | tab icon or none | panel tab contribution | label text | no sort; active tab selection | compact 28px, regular 32px | tab selection | hidden when no tabs. |
| editor-host-content | N/A | N/A | none | surface model | host-specific | host-specific | host-specific | host-specific | delegated to editor-surface-hosts. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| overlay-host | overlay request | settings, confirm, command payload, operation, error | declared fields/actions | first safe action | close policy from overlay | overlay contract or local event | destructive copy required for destructive confirmations. |
| context-menu-host | context menu trigger | declared menu label | menu items | first enabled item | Escape/outside closes | UI binding command id | destructive menu item uses confirmation when declared. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Active activity | shell store | default/host contribution | activity switch | session state | shell integration test. |
| Primary/secondary selection | shell store | none | explorer or host selection | reset on activity/surface change | selection test. |
| Panel state | shell layout store | contribution defaults | toggle/resize/tab select | layout state when implemented | panel test. |
| Overlay state | shell overlay store | none | overlay open/close | session only | overlay test. |
| Server data | server state cache | API load | refresh/command result | backend source of saved data | API integration test. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Select activity/node | local shell event | shell selection handler | local UI-only | activity/node id | shell state | regions update. | forbidden/empty state. |
| Execute command | UI binding command id | command dispatcher | SemanticShell command runtime or typed backend API | command DTO | command result DTO | owning region, Panel, or overlay updates. | typed error remains visible. |
| Open overlay | overlay request | OverlayHost.open | local UI-only or operation overlay service | overlay model | overlay state | overlay renders above frame. | invalid payload renders error UI. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Validate bindings and visible command states before render. |
| Backend validation | yes | Commands validate through runtime or typed API. |
| Product-rule validation | yes | Product rules enter through declared contribution contracts. |
| Permission/security | yes | Hidden/disabled/forbidden state enforced by contribution predicates and command state. |
| CSRF/session | yes | Browser calls inherit host product session and CSRF policy. |
| SHACL/Jena | no | N/A: component shell displays reports but does not own semantic validation. |
| No-secret logging | yes | Shell errors and logs redact secrets. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Regions are labelled for top bar, navigation, editor, complementary secondary, panel, and dialogs. |
| Keyboard navigation | Global chrome, navigation, editor commands, editor body, secondary, panel, overlay. |
| Focus order/restore | Overlays restore focus to trigger. |
| Screen reader text | Icon-only controls have labels. |
| Contrast/tokens | shell focus, text, border, and status variables. |
| Reduced motion | all transitions respect reduced motion. |
| Disabled explanation | disabled controls expose reason. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | workbench region spacing and primitive gaps. |
| Typography | UI font and type roles from workbench. |
| Color | shell variables only. |
| Border/radius/elevation | shell borders, split panes, overlay elevation. |
| Icon size | ActivityBar and toolbar icon sizes from primitive API. |
| Density | compact/regular region and row sizes. |
| States | active, hover, focus, selected, collapsed, empty, loading, error, forbidden. |
| Responsive behavior | shell-frame pane constraints. |
| Primitive source | SemanticShell primitive wrappers. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | Update when UI binding/theme generated targets change. |
| Component specs | [[ApplicationShell/SemanticShell/05-frontend/components/app-shell]], [[ApplicationShell/SemanticShell/05-frontend/components/top-bar]], [[ApplicationShell/SemanticShell/05-frontend/components/activity-bar]], [[ApplicationShell/SemanticShell/05-frontend/components/editor-area]] | Sibling component changes require aggregate tree review. |
| UI binding | [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | Binding schema changes update command/control manifests. |

### Acceptance criteria

- [ ] AppShell composes every required shell region without duplicate product shell chrome.
- [ ] Every behavior-bearing control uses a shell primitive, selector, label, and command/event id.
- [ ] Empty/loading/error/unsupported states appear in the owning region.
- [ ] Overlay and context-menu behavior routes through shell hosts only.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/shell-components.md`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/shell-components.md`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm this assigned note has no validator errors.
4. When implementation exists, run the component or visual checks listed in this section.
