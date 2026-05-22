---
id: operation-status-ui
status: draft
kind: frontend
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Operation Status UI

Operation status shows current handoff or command progress.

No queue in current scope.

## Purpose

Define the UI behavior for Operation Status UI.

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
Task row: `IRT-248`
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
| `shell.operation.status.ui.open` | Operation Status UI | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.operation.status.ui.open` | `data-testid="shell.operation.status.ui.open"; aria-label="Open Operation Status UI"` |
| `shell.operation.status.ui.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.operation.status.ui.refresh` | `data-testid="shell.operation.status.ui.refresh"` |
| `shell.operation.status.ui.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.operation.status.ui.filter.local` | `data-testid="shell.operation.status.ui.search"` |
| `shell.operation.status.ui.list` | Operation Status UI list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.operation.status.ui.select` | `data-testid="shell.operation.status.ui.list"; role="tree" or role="table"` |
| `shell.operation.status.ui.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.operation.status.ui.apply` | `data-testid="shell.operation.status.ui.primary"` |
| `shell.operation.status.ui.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.operation.status.ui.select` | `data-testid="shell.operation.status.ui.details"` |
| `shell.operation.status.ui.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.operation.status.ui.cancel` | `data-testid="shell.operation.status.ui.cancel"` |
| `shell.operation.status.ui.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.operation.status.ui.submit` | `data-testid="shell.operation.status.ui.submit"` |
| `shell.operation.status.ui.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.operation.status.ui.error"; role="alert"` |
| `shell.operation.status.ui.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.operation.status.ui.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.operation.status.ui.open` | ActivityBar/Explorer/menu selection | `OperationStatusUiContribution.open` | `local shell selection` | `none` | `OperationStatusUiViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.operation.status.ui.refresh` | Refresh button or initial load | `OperationStatusUiApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `OperationStatusUiView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.operation.status.ui.validate` | Field blur, form submit, or explicit validate command | `OperationStatusUiApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `OperationStatusUiCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.operation.status.ui.apply` | Primary action / Apply / Save / Compile | `OperationStatusUiApi.apply` | `POST SemanticShell command runtime service` | `OperationStatusUiCommandInput` | `OperationStatusUiCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.operation.status.ui.cancel` | Cancel button or Escape | `OperationStatusUiDialog.cancel` | `local UI-only` | `none` | `OperationStatusUiViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/operation-status-ui.md` plus row `IRT-248` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-248`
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
| GF-IRT-248-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | Operation Status UI |
| Component type | panel |
| Atomic Design level | molecule |
| Owner | SemanticShell |
| Status | draft |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]], [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog]], [[ApplicationShell/SemanticShell/05-frontend/components/panel]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | N/A: shell-local component, no standalone product route. |
| ActivityBar | N/A unless a consuming activity exposes an entry. |
| ExplorerPane | N/A unless a consuming activity exposes a node. |
| EditorArea | N/A: status is shown in Panel, toast, or OperationDialog rather than a primary editor. |
| SecondarySideBar | Shows selection details only when this component or consuming surface publishes secondary selection. |
| Panel | Non-blocking progress, logs, and terminal results render in Panel when routed. |
| OverlayHost/toast | Blocking progress renders through OverlayHost and OperationDialog. |
| Session prerequisite | Inherited from host product. |
| Permissions | Contribution visibility and command state determine hidden, disabled, or forbidden behavior. |
| Unauthenticated behavior | Host product handles auth before SemanticShell mounts. |
| Unauthorized behavior | Render forbidden/disabled state without executing commands. |

### Wireframe

```text
Panel/toast status: [badge] current operation title [progress]
OperationDialog: title, progress, log body scroll, terminal error/success, actions
No queue list is rendered in current scope.
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| Status summary | Current operation title, state badge, latest safe message | Status label, progress text | running, success, failure |
| Progress region | Determinate or indeterminate progress | Progress label | pending, running, terminal |
| Terminal result | Success or failure message | success/error label | visible until dismissed |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| shell.operation.status.current | Current operation | status | none | Panel/toast/status slot | Announces current operation state. | Operation exists. | N/A display state. | operation event stream | N/A | `data-testid="shell.operation.status.current"`, `aria-live="polite"`. |
| shell.operation.status.progress | Progress | progress | none | Status body or OperationDialog | Shows progress. | Progress is reported. | N/A display state. | operation overlay contract | N/A | `data-testid="shell.operation.status.progress"`. |
| shell.operation.status.details | View details | button | none | Status summary | Focuses Panel output or dialog log. | Details target exists. | No detail target. | local UI-only focus event | Enter/Space | command button selector or `data-testid="shell.operation.status.details"`. |
| shell.operation.status.close | Close | button | X | Terminal status or dialog footer | Dismisses terminal status. | Operation terminal and close policy allows. | Close blocked while running. | local UI-only close event | Escape when allowed | `data-testid="shell.operation.status.close"`. |
| shell.operation.status.error | Error | alert | AlertTriangle | Status summary/dialog | Announces terminal failure. | Failure exists. | N/A display state. | failed operation result | focusable alert | `data-testid="shell.operation.status.error"`, `role="alert"`. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | none | N/A | N/A | N/A | N/A | N/A | N/A: no operation queue, table, tree, or list in current scope. |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| operation-dialog | Blocking operation starts | Operation title | progress, logs, terminal actions | dialog title | close only when policy allows | operation overlay contract | N/A unless command declares destructive confirmation. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| Current operation | operation runtime | command start | operation events | active until terminal/closed | operation test. |
| Status visibility | shell panel/overlay state | operation route request | local close or terminal policy | session UI state | component test. |
| Terminal result | command runtime | operation completes | command result | durable only when routed to Panel/backend | command result test. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Start operation | declared command | command dispatcher | SemanticShell command runtime | command input DTO | operation id/result DTO | running status appears. | rejection appears in owner surface or Panel. |
| Append event | operation event stream | OperationStatus handler | operation overlay runtime | operation event DTO | updated status model | progress/log updates. | event failure keeps last safe state and shows error. |
| Close terminal status | local UI-only | OperationStatus close handler | local UI-only | none | UI state | status/dialog closes and focus restores. | blocked when close policy disallows. |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Close and detail controls validate operation state before action. |
| Backend validation | yes | Operation command validates input before event stream starts. |
| Product-rule validation | no | N/A: generic shell status does not define product rules. |
| Permission/security | yes | Forbidden command state prevents operation start. |
| CSRF/session | yes | Browser commands inherit host product session and CSRF policy. |
| SHACL/Jena | no | N/A: status UI displays reports only when routed by another validator. |
| No-secret logging | yes | Operation messages must not include passwords, tokens, or secrets. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Progress is status; terminal failure is alert. |
| Keyboard navigation | Close and details are tabbable when visible. |
| Focus order/restore | Dialog restores focus to command source. |
| Screen reader text | Status badges include text labels. |
| Contrast/tokens | success, warning, danger, and focus variables. |
| Reduced motion | Progress and toast motion respect reduced motion. |
| Disabled explanation | Close blocked reason is visible or accessible. |

### Design tokens and styling

| Area | Specification |
|---|---|
| Spacing | Panel and dialog spacing from shell primitives. |
| Typography | UI font from theme. |
| Color | `--shell-success`, `--shell-warning`, `--shell-danger`. |
| Border/radius/elevation | Dialog and Panel primitives. |
| Icon size | shell status/icon size. |
| Density | compact/regular primitive sizes. |
| States | running, success, failure, blocked-close, loading. |
| Responsive behavior | log/output body scrolls, header/actions fixed. |
| Primitive source | Progress, StatusBadge, Alert, Dialog, Button wrappers. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated-files manifest | This note's `## Required generated files manifest — 2026-05-20` | Update if operation overlay contract generation changes. |
| Operation dialog | [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog]] | Dialog model or close policy changes update this UI. |
| Panel | [[ApplicationShell/SemanticShell/05-frontend/components/panel]] | Panel output routing changes update status placement. |

### Acceptance criteria

- [ ] Running, success, failure, and blocked-close states are visually and textually distinct.
- [ ] No queue or scheduler UI is shown.
- [ ] Blocking operations use OperationDialog; non-blocking durable output uses Panel or toast.
- [ ] Failure remains visible until readable and dismissible.

### Verification steps

1. `git diff --check -- ApplicationShell/SemanticShell/05-frontend/operation-status-ui.md`
2. `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/operation-status-ui.md`
3. `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell` and confirm this assigned note has no validator errors.
4. When implementation exists, run the component or visual checks listed in this section.
