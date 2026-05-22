---
id: leumitdb-connection-profile-management
status: draft
kind: frontend
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Connection Profile Management

Connections activity manages per-user IBM i connection profiles.

Profile editor fields:

```text
name
host
defaultSchema
tlsEnabled
IBM i username
IBM i password
```

No custom port field is shown. TLS choice decides 8471 or 9471.

Actions:

```text
testConnectionProfile
connectConnectionProfile
disconnectConnectionProfile
updateConnectionProfile
deleteConnectionProfile
```

Connect sets active runtime connection for current LeumitDB user.

Active state is shown per current user.

No metadata import happens here.

## Purpose

Define the UI behavior for Connection Profile Management.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when relevant.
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

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.


## Complete UI component specification — 2026-05-20

### Component identity

| Item | Value |
|---|---|
| Component name | `ConnectionProfileForm` / `ConnectionProfileManagement` |
| Component type | `form` rendered in EditorArea with operation dialogs |
| Atomic Design level | organism |
| Owner/status | LeumitDB / draft |
| Consumed contracts/specs | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]], [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]], [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]], [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]] |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No standalone browser route. Reachable inside authenticated LeumitDB shell through the Connections activity. |
| ActivityBar | `connections.activity` / `Connections` selected. |
| ExplorerPane | Connection profile folder/node selected; node kind `connectionProfile`; surface binding `connectionProfile.form`. |
| EditorArea | Surface id `connectionProfile.form`; renders editable connection profile fields and command toolbar. |
| SecondarySideBar | Shows selected field help, validation issue detail, active connection/test result detail, or empty guidance. |
| Panel | Shows non-blocking test/connect/disconnect results, stale save errors, and command logs. |
| OverlayHost/dialog/toast | Test/connect operations may use OperationDialog; delete uses destructive confirmation; save success may toast. |
| Session prerequisite | `GET /api/leumitdb/me` has succeeded. |
| Role/permission visibility | Per-user profile management for authenticated users; admin role is not required unless a successor permissions contract says otherwise. |
| Unauthenticated behavior | Login state only; contribution is not mounted. |
| Unauthorized behavior | Forbidden EditorArea state; password fields and destructive controls are hidden. |

### Wireframe

```text
ActivityBar: [Connections*]
ExplorerPane: Connections
  Connection profiles
    PROD *
    TEST
EditorArea: Connection profile: PROD             [Save] [Test] [Connect] [Disconnect] [Delete]
  ┌─ Profile ──────────────────────────────────────────────────────────┐
  │ Name *              [PROD________________]                         │
  │ Host *              [ibmi.example.org____]                         │
  │ Default schema      [CLAIMS______________]                         │
  │ TLS enabled         [x] Uses port 9471; unchecked uses 8471         │
  │ IBM i username *    [QUSER______________]                          │
  │ IBM i password      [••••••••___________] [Clear entered password] │
  └────────────────────────────────────────────────────────────────────┘
  Loading: skeleton form. Empty: select or create a profile. Error: inline + Panel.
SecondarySideBar: field help / validation / active connection details
Panel: command output and operation logs
Narrow layout: toolbar wraps; fields stack one per row.
```

### Visual anatomy

- Toolbar slot: Save, Test, Connect, Disconnect, Delete with disabled reasons.
- Form slot: Profile identity, IBM i host/schema/TLS, IBM i credential entry.
- Security hint slot: explains TLS port rule and password handling.
- Validation slot: field-level messages beside inputs and summary alert above the form.
- Operation slot: OverlayHost for long-running test/connect/delete confirmation; Panel for result details.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `connectionProfile.open` | Connection profile | explorer node | key | ExplorerPane | Opens selected profile form. | Authenticated and profile node exists. | No profile selected or unauthorized. | local shell selection -> `connectionProfile.form` | Enter | `data-testid="connectionProfile.open"` |
| `connectionProfile.name` | Name | text input | none | Form | Edits profile name. | Editable profile draft. | Read-only/forbidden. | draft state, saved by `updateConnectionProfile` | Tab, text | `data-testid="connectionProfile.name"` |
| `connectionProfile.host` | Host | text input | none | Form | Edits IBM i host. | Editable profile draft. | Read-only/forbidden. | draft state | Tab, text | `data-testid="connectionProfile.host"` |
| `connectionProfile.defaultSchema` | Default schema | text input | none | Form | Edits default schema. | Editable profile draft. | Read-only/forbidden. | draft state | Tab, text | `data-testid="connectionProfile.defaultSchema"` |
| `connectionProfile.tlsEnabled` | TLS enabled | checkbox | shield | Form | Toggles TLS and implied port. | Editable profile draft. | Read-only/forbidden. | draft state | Space | `data-testid="connectionProfile.tlsEnabled"` |
| `connectionProfile.ibmiUsername` | IBM i username | text input | user | Form | Edits IBM i username. | Editable profile draft. | Read-only/forbidden. | draft state | Tab, text | `data-testid="connectionProfile.ibmiUsername"` |
| `connectionProfile.ibmiPassword` | IBM i password | password input | lock | Form | Accepts a new secret value; never displays saved password. | Editable profile draft. | Read-only/forbidden. | draft state; submitted only when changed | Tab, text | `data-testid="connectionProfile.ibmiPassword"; autocomplete="new-password"` |
| `connectionProfile.save` | Save | primary button | save | Toolbar | Persists profile fields. | Required fields valid and dirty. | No changes or validation errors. | `updateConnectionProfile` | Ctrl/Cmd+S, Enter on valid form | `data-testid="connectionProfile.save"` |
| `connectionProfile.test` | Test | button | activity | Toolbar | Tests credentials and host without activating runtime connection. | Saved or valid draft profile exists. | Missing required fields or operation pending. | `testConnectionProfile` | Enter/Space | `data-testid="connectionProfile.test"` |
| `connectionProfile.connect` | Connect | button | plug | Toolbar | Sets active runtime connection for current LeumitDB user. | Profile saved and not already active. | Unsaved invalid profile, pending operation, or already active. | `connectConnectionProfile` | Enter/Space | `data-testid="connectionProfile.connect"` |
| `connectionProfile.disconnect` | Disconnect | button | unplug | Toolbar | Clears active runtime connection for current user. | This profile is active. | Profile is not active or operation pending. | `disconnectConnectionProfile` | Enter/Space | `data-testid="connectionProfile.disconnect"` |
| `connectionProfile.delete` | Delete | destructive button | trash | Toolbar | Opens destructive confirmation. | Existing profile and deletion allowed. | New/unsaved profile, active dependency, or unauthorized. | opens delete dialog -> `deleteConnectionProfile` | Enter/Space | `data-testid="connectionProfile.delete"` |
| `connectionProfile.error` | Profile error | alert | alert | Form/Panel | Shows validation or command failure. | Error exists. | Hidden otherwise. | Display state | N/A | `data-testid="connectionProfile.error"; role="alert"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `connectionProfile.tree.folder` | folder node | Connection profiles | folder | profile collection | shell tree folder | fixed before profile nodes | expands/collapses profile group | `No connection profiles.` |
| `connectionProfile.tree.profile` | `connectionProfile` node | profile name | key | profile name, active flag | active badge when current runtime profile | alphabetic by name | selecting node opens `connectionProfile.form` | N/A |
| `connectionProfile.form.fields` | form field stack | Profile fields | form | profile draft fields | labelled controls | no table sort/filter | field focus updates SecondarySideBar help | empty guidance when no profile selected |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `connectionProfile.testOperation` | Test | `Testing connection profile` | Cancel if abortable; progress log | Cancel | Escape/cancel aborts only safe request | `testConnectionProfile` |
| `connectionProfile.connectOperation` | Connect | `Connecting profile` | Cancel if abortable; progress log | Cancel | Escape/cancel aborts only before backend activation | `connectConnectionProfile` |
| `connectionProfile.deleteConfirm` | Delete | `Delete connection profile {name}?` | Cancel, Delete; copy warns that active/runtime use may block deletion | Cancel | Escape closes without deleting | `deleteConnectionProfile` |
| `connectionProfile.saveToast` | Save result | `Connection profile saved` or safe error | Dismiss | N/A | Auto-dismiss; focus stays on Save | `updateConnectionProfile` |

### State ownership

| State | Owner |
|---|---|
| Local component state | input draft, dirty flags, password-entered flag, focused field, inline validation messages. |
| Shell store state | active activity/node, selected field/issue secondary selection, overlay and Panel targets. |
| Server state cache | profile summary/detail, active current-user connection, command results. |
| Backend-saved state | profile name, host, default schema, TLS flag, IBM i username, encrypted IBM i password. |
| Operation/progress state | save/test/connect/disconnect/delete pending state and operation log. |
| Generated DTO state | command DTOs from command-contracts when generated outputs exist; adapters must stay contract-shaped. |
| Third-party runtime state | N/A. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open profile | local shell selection | `ConnectionsActivity.selectProfile` | local shell store | node id | `ShellSelectionState` | render `connectionProfile.form` | unsupported/forbidden state |
| Save/update | `updateConnectionProfile` | `ConnectionProfileForm.save` | connection profile command/service adapter | profile draft fields; include password only when entered | updated profile view | clear dirty/password draft; refresh tree | inline errors; Panel summary; no partial UI commit |
| Test | `testConnectionProfile` | `ConnectionProfileForm.test` | connection profile command/service adapter | profile id or validated draft | test result | Panel/OperationDialog success details | OperationDialog/Panel failure; keep draft |
| Connect | `connectConnectionProfile` | `ConnectionProfileForm.connect` | runtime connection command/service adapter | profile id | active connection state | mark active for current user; refresh dependent data | Panel error; active state unchanged |
| Disconnect | `disconnectConnectionProfile` | `ConnectionProfileForm.disconnect` | runtime connection command/service adapter | profile id/current user | disconnected state | clear active badge | Panel error; active state unchanged |
| Delete | `deleteConnectionProfile` | `ConnectionProfileForm.deleteConfirmed` | connection profile command/service adapter | profile id | delete result | remove node; clear selection | blocking error; row/node remains |

### Validation and security

- Client validation: `name`, `host`, and IBM i username are non-blank; default schema is optional; no custom port field exists; TLS implies port 9471 and non-TLS implies 8471.
- Backend validation: command/service layer is authoritative for host reachability, credential validity, ownership, active-connection effects, delete blockers, and secret persistence.
- Product-rule validation: connect affects only the current LeumitDB user's runtime connection and does not import metadata.
- Permission/session: all commands require authenticated session and profile ownership; unauthorized access renders forbidden state and never sends password fields.
- CSRF/session: same-origin browser API/session policy inherited from LeumitDB frontend API.
- Error-code mapping: field errors map to inputs; operation errors map to OperationDialog/Panel; no raw stack traces in the form.
- SHACL/Jena applicability: N/A. Profile CRUD and IBM i connectivity are not semantic graph/model validation.
- No-secret logging: never log IBM i password, encrypted secret, LeumitDB password, session id, or JDBC `avatica_password` values.

### Accessibility

- Form fields use visible labels and programmatic `aria-describedby` for help/error text.
- Focus order: ExplorerPane node -> toolbar -> fields top-to-bottom -> SecondarySideBar -> Panel.
- Delete dialog defaults focus to Cancel and restores focus to Delete after close.
- OperationDialog announces progress through `aria-live="polite"` and does not trap focus after completion.
- Disabled controls expose reasons in tooltip text and `aria-describedby`.
- Reduced motion uses static progress indicators.

### Design tokens and styling

- Use SemanticShell form, toolbar, button, alert, badge, and OperationDialog primitives.
- Spacing: `space.3` between fields, `space.4` between sections; compact density in ExplorerPane.
- Typography: shell body labels and monospace only for technical host/port hints.
- Colors: semantic success for active connection, warning for stale/dirty, danger for delete/error.
- Border/radius/elevation from shell surface tokens; focus ring uses shell focus-ring value.
- Responsive behavior: toolbar wraps; form becomes one-column below narrow width.

### Generated files and dependency links

- Generated-file manifest: see [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management#Required generated files manifest — 2026-05-20]].
- Direct dependencies: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] and [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]. Command payload changes require command handlers, validation, tests, and this manifest to change together.

### Acceptance criteria

- [ ] Connections activity reaches `connectionProfile.form` without mounting a second shell.
- [ ] All fields and commands listed above are present with disabled reasons and selectors.
- [ ] TLS controls imply 8471/9471 and no port field is rendered.
- [ ] Test/connect/disconnect/delete route through declared commands and show OperationDialog/Panel results.
- [ ] Password values are accepted only in password controls, cleared after settle, and never displayed/logged.
- [ ] Loading, empty, dirty, active, error, forbidden, and operation states are covered.

### Verification steps

- Manual: create/select a profile, edit fields, save, test, connect, disconnect, delete-cancel, and confirm no password is rendered after settle.
- Component: render field validation, disabled command reasons, operation progress, delete confirmation, active profile badge, and forbidden state.
- Contract: validate command ids against [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] and binding id against [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]].
- E2E: authenticated user reaches Connections -> profile form and exercises test/connect path when backend fixture is available; otherwise packet evidence must mark live IBM i connection out of scope.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-083`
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
| `leumitdb.connection.profile.management.open` | Connection Profile Management | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.connection.profile.management.open` | `data-testid="leumitdb.connection.profile.management.open"; aria-label="Open Connection Profile Management"` |
| `leumitdb.connection.profile.management.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.connection.profile.management.refresh` | `data-testid="leumitdb.connection.profile.management.refresh"` |
| `leumitdb.connection.profile.management.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.connection.profile.management.filter.local` | `data-testid="leumitdb.connection.profile.management.search"` |
| `leumitdb.connection.profile.management.list` | Connection Profile Management list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.connection.profile.management.select` | `data-testid="leumitdb.connection.profile.management.list"; role="tree" or role="table"` |
| `leumitdb.connection.profile.management.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.connection.profile.management.apply` | `data-testid="leumitdb.connection.profile.management.primary"` |
| `leumitdb.connection.profile.management.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.connection.profile.management.select` | `data-testid="leumitdb.connection.profile.management.details"` |
| `leumitdb.connection.profile.management.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.connection.profile.management.cancel` | `data-testid="leumitdb.connection.profile.management.cancel"` |
| `leumitdb.connection.profile.management.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.connection.profile.management.submit` | `data-testid="leumitdb.connection.profile.management.submit"` |
| `leumitdb.connection.profile.management.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.connection.profile.management.error"; role="alert"` |
| `leumitdb.connection.profile.management.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.connection.profile.management.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.connection.profile.management.open` | ActivityBar/Explorer/menu selection | `ConnectionProfileManagementContribution.open` | `local shell selection` | `none` | `ConnectionProfileManagementViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.connection.profile.management.refresh` | Refresh button or initial load | `ConnectionProfileManagementApi.refresh` | `GET /api/leumitdb/connection-profile-management` | `query params from filter state` | `ConnectionProfileManagementView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.connection.profile.management.validate` | Field blur, form submit, or explicit validate command | `ConnectionProfileManagementApi.validate` | `POST /api/leumitdb/connection-profile-management/validate or backend validation service` | `ConnectionProfileManagementRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.connection.profile.management.apply` | Primary action / Apply / Save / Compile | `ConnectionProfileManagementApi.apply` | `POST /api/leumitdb/connection-profile-management` | `ConnectionProfileManagementRequest` | `ConnectionProfileManagementResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.connection.profile.management.cancel` | Cancel button or Escape | `ConnectionProfileManagementDialog.cancel` | `local UI-only` | `none` | `ConnectionProfileManagementViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/connection-profile-management.md` plus row `IRT-083` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-083`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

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
| GF-IRT-083-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
