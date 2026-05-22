---
id: shell-frame
status: draft
kind: frontend
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Shell Frame

Shell frame is the fixed outer layout for SemanticShell products.

Visual sizing, density, icons, typography, selector rules, and screenshot acceptance are governed by [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract|Workbench Visual Contract]].

```text
AppShell
  TopBar
  ActivityBar
    Settings entry
  ExplorerPane
  EditorArea
    EditorSurfaceHost
  SecondarySideBar
    Secondary content
  Panel
  OverlayHost
```

One pane has one responsibility.

## Regions

| Region | Responsibility |
|---|---|
| TopBar | app identity, active activity label, global commands, compact status, contribution tray |
| ActivityBar | icon-only activity switcher and bottom settings entry |
| ExplorerPane | hierarchical manageable/displayable items for active activity |
| EditorArea | active editor surface variant for selected explorer node |
| SecondarySideBar | contributed secondary content for active editor selection; Inspector is one possible content kind |
| Panel | activity-contributed tabs for validation, logs, output, command results, diagnostics, progress |
| OverlayHost | Settings Surface, dialogs, confirmations, command payload forms, blocking operation dialogs |

## Layout behavior

- AppShell fills `100vw x 100vh`.
- TopBar, ActivityBar, toolbar rows, icon buttons, and collapsed Panel use fixed chrome sizes from the Workbench Visual Contract.
- ExplorerPane is horizontally resizable with bounded split-pane sizing.
- EditorArea fills the remaining width and must not shrink below the Workbench Visual Contract minimum.
- SecondarySideBar is horizontally resizable with bounded split-pane sizing.
- SecondarySideBar is hidden when there is no active secondary selection and no active secondary contribution requests it.
- SecondarySideBar opens when the active editor sets secondary selection.
- SecondarySideBar can be hidden/shown by icon when active secondary selection exists.
- Panel is vertically resizable with bounded split-pane sizing.
- Panel is hidden when the active activity contributes no panel tabs.
- Panel can be hidden/shown by icon when panel tabs exist.
- Pane resize state belongs to shell layout state and is persisted separately from server data.

Default sizing:

| Region | Rule |
|---|---|
| TopBar | `48px` compact, `56px` regular |
| ActivityBar | `48px` fixed |
| ExplorerPane | `clamp(240px, 20%, 340px)` |
| EditorArea | remaining width, minimum `480px` |
| SecondarySideBar | `clamp(300px, 25%, 420px)` |
| Panel expanded | `clamp(220px, 30vh, 360px)` |
| Panel collapsed | `40px` |

## Scroll ownership

| Area | Scroll owner |
|---|---|
| ExplorerPane | tree body |
| EditorArea | active surface body |
| SecondarySideBar | inspector/body content |
| Panel | active panel tab body |
| OverlayHost dialogs | dialog body or log area only |

## Flow

```text
ActivityBar selection
  -> ExplorerPane root
  -> primary selection
  -> EditorArea resolves surface binding
  -> surface emits secondary selection
  -> SecondarySideBar resolves contributed secondary content
  -> Panel shows contributed output/diagnostic tabs when needed
```

## Rules

- Settings use OverlayHost. They do not appear as explorer nodes.
- Settings entry is the bottom icon in ActivityBar.
- Panel is not a primary editor.
- SecondarySideBar is not an independent navigation tree.
- Product contributions do not create shell regions.
- Product contributions fill EditorArea through surface bindings.
- Shell sections are panes, not cards.
- ExplorerPane rows are single-line object identifiers.

## Component specs

- [[ApplicationShell/SemanticShell/05-frontend/shell-components|Shell Components]]
- [[ApplicationShell/SemanticShell/05-frontend/components/app-shell|AppShell]]
- [[ApplicationShell/SemanticShell/05-frontend/components/top-bar|TopBar]]
- [[ApplicationShell/SemanticShell/05-frontend/components/activity-bar|ActivityBar]]
- [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane|ExplorerPane]]
- [[ApplicationShell/SemanticShell/05-frontend/components/editor-area|EditorArea]]
- [[ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar|SecondarySideBar]]
- [[ApplicationShell/SemanticShell/05-frontend/components/panel|Panel]]
- [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host|OverlayHost]]
- [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|OperationDialog]]
- [[ApplicationShell/SemanticShell/05-frontend/components/command-bar|CommandBar]]
- [[ApplicationShell/SemanticShell/05-frontend/components/context-menu-host|ContextMenuHost]]

## Purpose

Define the UI behavior for Shell Frame.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- This spec is the contract/model for its scope.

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
Task row: `IRT-254`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.shell.frame.open` | ActivityBar/Explorer/menu selection | `ShellFrameContribution.open` | `local shell selection` | `none` | `ShellFrameViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.shell.frame.refresh` | Refresh button or initial load | `ShellFrameApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ShellFrameView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.shell.frame.validate` | Field blur, form submit, or explicit validate command | `ShellFrameApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ShellFrameCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.shell.frame.apply` | Primary action / Apply / Save / Compile | `ShellFrameApi.apply` | `POST SemanticShell command runtime service` | `ShellFrameCommandInput` | `ShellFrameCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.shell.frame.cancel` | Cancel button or Escape | `ShellFrameDialog.cancel` | `local UI-only` | `none` | `ShellFrameViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/shell-frame.md` plus row `IRT-254` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-254`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-254-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | Shell Frame |
| Component type | layout |
| Atomic Design level | template |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/pane-rules]], [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract]], [[ApplicationShell/SemanticShell/05-frontend/shell-components]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: shell-local component, no standalone product route. |
| ActivityBar | N/A unless a consuming activity exposes an entry. |
| ExplorerPane | N/A unless a consuming activity exposes a node. |
| EditorArea | Frame places EditorArea as flexible center with min 480px. |
| SecondarySideBar | Shows selection details only when this component or consuming surface publishes secondary selection. |
| Panel | Frame places Panel at bottom with collapsed/expanded bounds. |
| OverlayHost/toast | OverlayHost is above all frame regions and not clipped. |
| Session prerequisite | Inherited from host product. |
| Permissions | Contribution visibility and command state determine hidden, disabled, or forbidden behavior. |
| Unauthenticated behavior | Host product handles auth before SemanticShell mounts. |
| Unauthorized behavior | Render forbidden/disabled state without executing commands. |

### Wireframe

```text
100vw x 100vh
TopBar 48/56px
ActivityBar 48px | ExplorerPane 240-340px | EditorArea min 480px | SecondarySideBar 300-420px
Panel 40px collapsed or 220-360px expanded
OverlayHost above complete frame
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| TopBar | global context | app/global labels | fixed |
| ActivityBar | activity icons | activity labels/icons | active, hover |
| ExplorerPane | tree region | Explorer label | open, resized, empty |
| EditorArea | primary editor | surface title | loading, selected, error |
| SecondarySideBar | secondary content | title/close | visible, closed |
| Panel | bottom output | tab labels | collapsed, expanded |
| OverlayHost | modal layer | overlay title | open, blocked |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| shell.explorer.resize | Resize explorer | split handle | none | Explorer/Editor boundary | Resizes ExplorerPane within bounds. | layout ready. | N/A. | local layout event | Arrow keys when focused | labelled separator handle. |
| shell.secondary.resize | Resize secondary | split handle | none | Editor/Secondary boundary | Resizes SecondarySideBar. | sidebar visible. | sidebar hidden. | local layout event | Arrow keys | labelled separator handle. |
| shell.secondary.close | Close secondary | icon button | X | Secondary header | Closes sidebar. | visible. | N/A. | local layout event | Enter/Space | `aria-label="Close secondary sidebar"`. |
| shell.panel.toggle | Toggle panel | button/tab | none | Panel header | Collapses/expands Panel. | panel tabs exist. | no tabs. | local layout event | Enter/Space | `aria-expanded`. |
| shell.panel.resize | Resize panel | split handle | none | Panel top boundary | Resizes expanded Panel. | panel expanded. | panel collapsed. | local layout event | Arrow keys | labelled separator handle. |
| shell.overlayHost | Overlay host | overlay root | none | frame root | Hosts modal/floating UI above panes. | overlay active. | N/A display state. | overlay contract/local event | focus enters overlay | `data-testid="shell.overlayHost"`. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | N/A | N/A | N/A | N/A | N/A: frame owns layout, not data rows; Explorer tree and Panel tabs are owned by component specs. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| shell-overlay-layer | overlay state active | overlay title | overlay-specific fields/actions | overlay-defined default | overlay close policy | overlay contract/local event | destructive copy owned by overlay spec. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Pane dimensions | shell layout store | defaults from workbench | split handle drag/keyboard | persisted layout state when implemented; invalid values reset | layout test. |
| Secondary visibility | shell layout store | contribution/selection state | close/open/constrained width | session/layout state | sidebar test. |
| Panel collapsed/height | shell layout store | contribution defaults | toggle/resize | session/layout state | panel layout test. |
| Active region content | component owners | active activity/surface | component-specific | not frame-owned | integration test. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Resize pane | local layout event | ShellFrame.resizePane | local UI-only | pane id and size | layout state | bounded size stored and rendered. | clamp to min/max. |
| Toggle panel | local layout event | ShellFrame.togglePanel | local UI-only | panel id | layout state | panel collapsed/expanded. | no-op with disabled reason when no tabs exist. |
| Close secondary | local layout event | ShellFrame.closeSecondary | local UI-only | none | layout state | sidebar closes and EditorArea remains usable. | no saved data loss. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Layout values are clamped to min/max bounds. |
| Backend validation | no | N/A: frame does not call backend. |
| Product-rule validation | no | N/A: product rules do not redefine frame. |
| Permission/security | yes | Product contributions cannot inject chrome outside declared regions. |
| CSRF/session | no | N/A: local layout events only. |
| SHACL/Jena | no | N/A: no semantic validation. |
| No-secret logging | yes | Layout errors include no secrets. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Split handles are labelled separators; regions have labels. |
| Keyboard navigation | handles and toggles are reachable by keyboard. |
| Focus order/restore | focus remains stable after resize/collapse. |
| Screen reader text | collapse/expand state announced. |
| Contrast/tokens | borders and focus ring use shell variables. |
| Reduced motion | pane transitions respect reduced motion. |
| Disabled explanation | no-tabs panel toggle exposes reason. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | frame gaps from workbench. |
| Typography | inherited UI font. |
| Color | shell background, surface, border, text variables. |
| Border/radius/elevation | pane borders and overlay elevation from shell. |
| Icon size | close/toggle icon size from primitive API. |
| Density | TopBar 48/56px, toolbar 28/32px. |
| States | resized, collapsed, expanded, hidden, focused, overlay active. |
| Responsive behavior | Secondary closes before EditorArea below 480px. |
| Primitive source | SplitPane, Button/IconButton, ScrollArea wrappers. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | Update if generated layout/theme dependencies change. |
| Pane rules | [[ApplicationShell/SemanticShell/05-frontend/pane-rules]] | Pane rule changes update frame behavior. |
| Workbench visual contract | [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract]] | Size and scroll changes update layout tests. |

### Acceptance criteria

- [ ] Frame fills `100vw x 100vh` with no overlapping regions at 1440px and 1920px.
- [ ] ExplorerPane, SecondarySideBar, and Panel obey min/default/max bounds.
- [ ] SecondarySideBar closes before EditorArea shrinks below 480px.
- [ ] Pane headers remain fixed while bodies scroll.
- [ ] OverlayHost is not clipped by panes.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/shell-frame.md`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/shell-frame.md`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm this assigned note has no validator errors.
4. When implementation exists, run the component or visual checks listed in this section.

## Spec amendment — Settings Surface in OverlayHost — 2026-05-21

Settings are a tabbed OverlayHost surface. They remain outside ActivityBar activity selection, ExplorerPane, EditorArea, SecondarySideBar, and Panel.

```text
Shell frame
  ActivityBar bottom settings icon
  OverlayHost
    SettingsSurface
      Shell Tabs
        shell.settings.appearance
        client-contributed settings tabs
```

Frame-level invariant: when Settings is closed, no overlay element may block pointer or keyboard interaction with shell regions.

## Spec amendment — TopBar User Management overlay — 2026-05-21

Shell frame includes a first-class admin-only User Management entry in the TopBar far-right utility cluster. This entry opens `OverlayHost` kind `user-management`; it does not affect ActivityBar selection, ExplorerPane trees, EditorArea, SecondarySideBar, or Panel layout.

Frame-level invariant: Settings and User Management overlays share OverlayHost stack behavior, focus trap, focus return, and closed-overlay hit-test guarantees.
