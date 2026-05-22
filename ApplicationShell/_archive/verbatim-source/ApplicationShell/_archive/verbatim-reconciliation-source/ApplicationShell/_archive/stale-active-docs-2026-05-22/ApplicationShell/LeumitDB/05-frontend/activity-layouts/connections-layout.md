---
id: leumitdb-connections-layout
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/LeumitDB/03-architecture/activity-model.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/04-contracts/ui-bindings.md
testingDeps:
  - SemanticShell shell components implemented
  - LeumitDB frontend running
  - connection profile CRUD backend implemented
  - OperationDialog implemented
---

# Connections Activity Layout

## Purpose

Manage per-user IBM i connection profiles and active runtime connection.

## Local navigation

- Tree and editor behavior: [[ApplicationShell/LeumitDB/05-frontend/connections-tree]] and [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]].
- Form surface binding: [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]].
- Test selectors: [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]].


## Concrete UI description

Shared and contribution-specific UI details: [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]].

## ActivityBar

Entry:

```text
id: connections.activity
label: Connections
icon: database/server connection icon
```

Selecting this activity loads `connections.explorer` and selects the first saved `connectionProfile` when one exists.

## ExplorerPane

Header:

```text
Connections
```

No permanent New or Refresh buttons appear in the ExplorerPane header.

Tree shape:

```text
connectionProfile: {profileName}
```

Row content:

```text
status dot + profile name
```

Host, schema, TLS, active state, and last result stay in `connectionProfile.form`.

Context menu commands:

```text
testConnectionProfile
connectConnectionProfile
disconnectConnectionProfile
updateConnectionProfile
deleteConnectionProfile
```

Empty state:

```text
No connection profiles
Create a profile from the root/context command or empty editor action.
```

## EditorArea

Primary binding:

```text
connectionProfile -> connectionProfile.form -> form-details
```

Form sections:

```text
Profile
  name
  host
  defaultSchema
  tlsEnabled
Credentials
  IBM i username
  IBM i password / password set state
Runtime
  active runtime connection status
  last test result
```

Toolbar commands:

```text
Save profile -> updateConnectionProfile
Test connection -> testConnectionProfile
Connect -> connectConnectionProfile
Disconnect -> disconnectConnectionProfile
Delete -> deleteConnectionProfile
```

Disabled states:

```text
Connect disabled when profile is already active
Disconnect disabled when profile is not active
Test disabled when required fields are missing
Save disabled when form is unchanged or invalid
```

## SecondarySideBar

Default: closed or empty.

Secondary selection is field-level only in current scope.

Secondary content may show:

```text
selected field help
blocking issue details
connection/test result detail only inside OperationDialog or Runtime section
```

It does not show a second navigation tree.

## Panel

Activity-contributed tabs are used for:

```text
connection operation terminal summary
operation output when explicitly opened
```

Routine connect/test progress uses OperationDialog, not Panel.

## OverlayHost

Uses:

```text
OperationDialog for test/connect/disconnect
confirm dialog for deleteConnectionProfile
settings modal from shell
```

OperationDialog logs must not show password values.

## Loading/error states

```text
loading profiles -> ExplorerPane skeleton + EditorArea loading state
load failure -> ExplorerPane error text + retry command
selected profile missing -> EditorArea unsupported/empty state
```

## E2E selectors

```text
activity.connections
connections.newProfile
connections.explorer.profile.{profileName}
connectionProfile.name
connectionProfile.host
connectionProfile.defaultSchema
connectionProfile.tlsEnabled
connectionProfile.ibmiUsername
connectionProfile.ibmiPassword
connectionProfile.test
connectionProfile.connect
connectionProfile.disconnect
connectionProfile.save
connectionProfile.delete
connectionProfile.status
```

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-frame]]
- [[ApplicationShell/SemanticShell/05-frontend/shell-components]]
- [[ApplicationShell/LeumitDB/03-architecture/activity-model]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Blocking backend failures appear in the owning editor-top banner or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-076`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.connections.layout.open` | ActivityBar/Explorer/menu selection | `ConnectionsLayoutContribution.open` | `local shell selection` | `none` | `ConnectionsLayoutViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.connections.layout.refresh` | Refresh button or initial load | `ConnectionsLayoutApi.refresh` | `GET /api/leumitdb/connections-layout` | `query params from filter state` | `ConnectionsLayoutView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.connections.layout.validate` | Field blur, form submit, or explicit validate command | `ConnectionsLayoutApi.validate` | `POST /api/leumitdb/connections-layout/validate or backend validation service` | `ConnectionsLayoutRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.connections.layout.apply` | Primary action / Apply / Save / Compile | `ConnectionsLayoutApi.apply` | `POST /api/leumitdb/connections-layout` | `ConnectionsLayoutRequest` | `ConnectionsLayoutResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.connections.layout.cancel` | Cancel button or Escape | `ConnectionsLayoutDialog.cancel` | `local UI-only` | `none` | `ConnectionsLayoutViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout.md` plus row `IRT-076` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-076`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/ui-bindings` | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/requirements]] | requirements input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/secondary-selection.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/surface-binding-manifest.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-command-bar-context-menu-drift.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-secondary-selection-retained.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-metadata-graph-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-sql-code-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-surface-bindings.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/executable-checks]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/requirements]] | requirements input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/schemas/ui-binding-manifest.schema.json]] | schema input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-missing-context-menu-command.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/invalid-secondary-binding-target.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/examples/valid-ui-bindings.json]] | fixture/example input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/contract-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/executable-checks]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/ui-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-076-001 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |
| GF-IRT-076-002 | N/A | Direct dependency `LeumitDB/ui-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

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
| Component name | `ConnectionsActivityLayout` |
| Component type | `page` / shell activity layout |
| Atomic Design level | page |
| Owner | LeumitDB |
| Status | draft; blocks implementation if this section drifts from code |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/shell-frame]], [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]], [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | No standalone browser route is required; reachable inside the authenticated LeumitDB workbench. |
| ActivityBar | `connections.activity` labelled `Connections` with `database/server connection icon`. |
| ExplorerPane | Activity explorer renders only the tree described below for this activity. |
| EditorArea | Renders declared surface bindings for the selected tree node: `connectionProfile.form -> form-details`. |
| SecondarySideBar | Follows editor secondary selection and shows field, row, graph, code-range, operation, or empty guidance owned by the active surface. |
| Panel | Shows command output, validation summaries, preview/import/compile/restore logs, or empty state as declared by the activity. |
| OverlayHost/toast | Hosts OperationDialog, confirmation dialogs, command payload dialogs, and copy/success toasts declared below. |
| Session prerequisite | `GET /api/leumitdb/me` succeeds before this activity mounts. |
| Permissions | Role/ownership gates hide or disable restricted nodes and commands before dispatch. |
| Unauthenticated behavior | Login screen only; no activity tree or editor surface is mounted. |
| Unauthorized behavior | Forbidden EditorArea state or hidden activity/node with no destructive controls. |

### Wireframe

```text
┌ ActivityBar ┬ ExplorerPane: Connections ┬ EditorArea: selected surface ┬ SecondarySideBar ┐
│ Connections    │ connectionProfile: {profileName} │ command bar + host body │ selected detail │
│            │ empty/loading/error    │ validation/status    │ or guidance     │
└────────────┴────────────────────────┴──────────────────────┴─────────────────┘
Panel: activity output and diagnostics; OverlayHost: blocking operations and confirmations
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| ActivityBar item | Activity entry | `Connections` / `database/server connection icon` | visible, selected, hidden, disabled |
| Explorer header | Activity title and optional refresh/root command if declared in this file | `Connections` | loading, empty, failure |
| Explorer tree | Activity-specific grouping rows and domain nodes | node labels and icons from tree manifest | selected, expanded, collapsed, read-only, forbidden |
| Editor command bar | Commands for selected surface | labels from controls manifest | enabled, disabled with reason, pending |
| Editor host body | Form, table, graph, or code host resolved by surface binding | host title and field/table labels | loading, empty, dirty, valid, invalid, error |
| SecondarySideBar | Context detail for selected field/row/range/node | detail title and action labels | empty, selected, validation issue |
| Panel | Non-blocking output, preview, logs, diagnostics | tab labels from activity spec | empty, running, success, failure |
| OverlayHost | OperationDialog, confirmation, payload dialog | title and action labels from overlay manifest | open, blocked while running, terminal success, terminal error |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `connections.activity.open` | Connections | activity button | database | ActivityBar | Activates Connections activity and loads profiles. | Authenticated user. | Login required. | `connections.layout.open` | Enter/Space | `data-testid="activity.connections"; aria-label="Connections"` |
| `connections.profile.open` | Connection profile | tree row | key | ExplorerPane | Selects profile and opens form. | Profile row exists. | No profiles loaded. | `connections.profile.select` | Enter | `data-testid="connections.explorer.profile"` |
| `connections.profile.save` | Save profile | primary button | save | EditorArea toolbar | Persists profile fields. | Form dirty and valid. | No changes or validation errors. | `updateConnectionProfile` | Ctrl/Cmd+S | `data-testid="connectionProfile.save"` |
| `connections.profile.test` | Test connection | button | activity | EditorArea toolbar | Runs safe connection test without activating profile. | Required fields present and no operation pending. | Missing fields or operation pending. | `testConnectionProfile` | Enter/Space | `data-testid="connectionProfile.test"` |
| `connections.profile.connect` | Connect | button | plug | EditorArea toolbar | Makes this the active runtime connection. | Saved profile is not active. | Already active, invalid, or operation pending. | `connectConnectionProfile` | Enter/Space | `data-testid="connectionProfile.connect"` |
| `connections.profile.disconnect` | Disconnect | button | unplug | EditorArea toolbar | Clears active runtime connection. | Profile is active. | Profile is not active. | `disconnectConnectionProfile` | Enter/Space | `data-testid="connectionProfile.disconnect"` |
| `connections.profile.delete` | Delete | destructive button | trash | EditorArea toolbar | Opens delete confirmation. | Existing profile and deletion allowed. | Unsaved, active dependency, or unauthorized. | `deleteConnectionProfile` | Enter/Space | `data-testid="connectionProfile.delete"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| `connections.layout.tree` | connectionProfile | Profile name | key/status dot | profile id, name, active flag | status dot plus profile name | alphabetic by profile name | select opens `connectionProfile.form` | No connection profiles |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| `connections.testOperation` | Test connection button | Testing connection | Progress log, terminal result, Close | Close when allowed | Blocks background until terminal result for blocking tests | `testConnectionProfile` | N/A: operation is non-destructive |
| `connections.deleteConfirm` | Delete button | Delete connection profile | Cancel, Delete | Cancel | Escape/cancel closes and restores focus | `deleteConnectionProfile` | Delete selected connection profile. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| `connections.layout.activeSelection` | SemanticShell shell store | Activity or explorer selection | User selects tree row, table row, graph item, or editor field | Session state; reset on activity change or object deletion | Shell integration test |
| `connections.layout.serverData` | Server state cache | Initial load or refresh command | Command/API success replaces cache | Invalidated by logout, explicit refresh, save, delete, compile, publish, import, or restore as applicable | API/component integration test |
| `connections.layout.draft` | Component or host-local state | Selected object data or empty create model | Field edit, table edit, graph edit, code edit, dialog input | Discarded on cancel or persisted only through declared command/API | Component test |
| `connections.layout.operation` | Operation/progress state | Command start | Operation events and terminal result | Cleared after terminal success/failure and evidence is routed to Panel when configured | OperationDialog test |
| `connections.layout.generatedDto` | Generated contract DTO state | Contract codegen output or handwritten fallback declared by packet | Updated only by contract/codegen change | Repository artifact; no runtime mutation | Contract-pack validator |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open ConnectionsActivityLayout | `connections.layout.open` | Contribution activity or tree selection handler | Local shell selection | `none` | `ConnectionsActivityLayoutViewState` | Selects activity/node and resolves declared surface binding | Forbidden or empty state without shell crash |
| Refresh ConnectionsActivityLayout | `connections.layout.refresh` | Activity or surface refresh handler | Typed LeumitDB frontend API or command runtime service | Filter/selection query DTO | `ConnectionsActivityLayoutView` | Replaces server cache and clears stale marker | Keeps previous data marked stale and shows Panel/EditorArea error |
| Validate ConnectionsActivityLayout | `connections.layout.validate` | Field blur, command preflight, or explicit validate handler | Backend validation service when persistence or semantic validation is required | `ConnectionsActivityLayoutCommandInput` | `ValidationIssue[]` | Enables action or renders field/summary issues | Blocks unsafe command and focuses first issue |
| Apply primary change | `connections.layout.apply` | CommandBar or host submit handler | Declared backend command/API for selected object | `ConnectionsActivityLayoutCommandInput` | `ConnectionsActivityLayoutCommandResult` | Persists data, refreshes affected surfaces, routes result to Panel when configured | No partial UI commit; typed error remains visible |
| Cancel local edit | `connections.layout.cancel` | Escape key, Cancel button, or host discard handler | Local UI-only | `none` | `ConnectionsActivityLayoutViewState` | Discards unsaved draft and restores focus to trigger | N/A: local cancel cannot fail |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Required fields, selection prerequisites, dirty-state checks, disabled reasons, and destructive confirmation text are enforced before dispatch. |
| Backend validation | yes | Backend command/API remains authoritative for persistence, ownership, uniqueness, runtime availability, compile, publish, import, restore, and delete rules as applicable. |
| Product-rule validation | yes | LeumitDB permission and domain rules decide visible nodes, editable fields, and allowed commands. |
| Permission/security | yes | Browser calls use the authenticated LeumitDB session; unauthorized nodes are hidden or render a forbidden state with no destructive controls. |
| CSRF/session | yes | Same-origin session and CSRF policy from the LeumitDB frontend API applies to mutating calls. |
| SHACL/Jena | conditional | N/A: connection profiles use DTO/product-rule/backend validation, not RDF graph validation. |
| No-secret logging | yes | IBM i passwords, LeumitDB passwords, JDBC password values, session identifiers, and CSRF tokens are never rendered in Panel, OperationDialog, logs, telemetry, or copy text. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Activity buttons use `aria-label`; trees use `role="tree"`; tables use `role="table"` or semantic table; alerts use `role="alert"`; dialogs use labelled dialog primitives. |
| Keyboard navigation | Tab order follows ActivityBar, ExplorerPane, EditorArea command bar, primary host content, SecondarySideBar, Panel, and OverlayHost when present. |
| Focus order/restore | Opening a surface moves focus to the surface heading or first enabled control; closing overlays restores focus to the trigger. |
| Screen reader text | Icon-only controls expose labels and disabled reasons; status changes use polite live regions except blocking errors. |
| Contrast/tokens | Uses SemanticShell theme tokens from [[ApplicationShell/SemanticShell/05-frontend/theme-system]] and LeumitDB theme usage from [[ApplicationShell/LeumitDB/05-frontend/theme-usage]]. |
| Reduced motion | Loading, progress, graph pan, and overlay transitions honor reduced-motion settings by removing non-essential animation. |
| Disabled explanation | Disabled controls expose reason text in tooltip, inline help, or adjacent validation summary. |

### Design tokens and styling

| Styling area | Specification |
|---|---|
| Spacing | Shell density tokens: compact tree rows, standard form gaps, command-bar spacing, Panel padding. |
| Typography | Shell title, section label, table header, body text, monospace code/JDBC URL tokens. |
| Color | Theme foreground/background, selected, hover, focus, warning, destructive, success, and muted tokens only. |
| Border/radius/elevation | Shell panel border, surface card radius, overlay elevation, focus ring tokens. |
| Icon size | Activity and tree icons use shell icon sizing; row action icons remain compact and labelled. |
| Density | Activity trees use compact density; authoring tables use dense table rows; forms use standard density. |
| States | Hover, focus-visible, selected, read-only, dirty, loading, error, forbidden, and empty states must be tokenized. |
| Responsive behavior | Narrow layouts preserve ActivityBar and stack or collapse sidebars according to SemanticShell pane rules. |
| Primitive source | SemanticShell UI primitive wrappers; no direct product-local raw primitive import unless a packet explicitly authorizes it. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated files manifest | See `## Required generated files manifest — 2026-05-20` in this note | Generated target, source manifest, and consuming packet must update together. |
| UI binding contract | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | Control ids, command placement, labels, and selectors change together. |
| Surface binding contract | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | Surface ids, host kind, secondary selection, and command context change together. |
| SemanticShell host rules | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] | Host props, state ownership, and validation display change together. |

### Acceptance criteria

- [ ] Component is reachable exactly through the specified shell entry and no detached shell frame is introduced.
- [ ] Every control in the controls manifest exists with matching label, icon, enabled state, disabled reason, command/API, keyboard path, and selector.
- [ ] Every table, tree, or list node/column in the manifest exists and uses the declared source fields and selection behavior.
- [ ] Every dialog, menu, popover, OperationDialog, and destructive confirmation follows the overlay manifest.
- [ ] Loading, empty, success, disabled, forbidden, stale, and error states render in the declared shell region.
- [ ] Commands and APIs match the command/API map and do not use undeclared endpoints or local-only shortcuts for backend changes.
- [ ] Validation and security rules block unsafe actions and display safe messages without secrets.
- [ ] Accessibility rules pass component-level keyboard, focus, ARIA, and screen-reader review.
- [ ] Generated-file and dependency impacts are updated when upstream contracts change.
- [ ] Visual layout matches the wireframe and design-system requirements.

### Verification steps

1. Inspect the rendered shell surface against the wireframe, anatomy, and controls manifest.
2. Run `python3 ApplicationShell/tools/validate-ui-component-specs.py --max-errors 200`.
3. Run contract/generated-file validators required by the implementation packet.
4. Verify success and failure paths for every command/API listed above with declared fixtures.
5. Record pass/fail evidence in the packet `verification.md` and incidents in `telemetry.md`.
