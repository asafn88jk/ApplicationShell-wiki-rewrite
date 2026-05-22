---
id: leumitdb-avatica-connection-panel
status: draft
kind: frontend
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Avatica Connection Panel

Show:

- published virtual databases;
- current user's connection profiles;
- Avatica server status;
- JDBC URL examples;
- copy JDBC URL action.

URL example:

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/{virtualDatabaseId}/{connectionProfileName};serialization=protobuf;authentication=BASIC;avatica_user={username};avatica_password={password}
```

Do not show IBM i passwords.

## Purpose

Define the UI behavior for Avatica Connection Panel.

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
| Component name | `AvaticaConnectionPanel` |
| Component type | `panel` rendered in the Management activity EditorArea |
| Atomic Design level | organism |
| Owner/status | LeumitDB / draft |
| Consumed contracts/specs | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]], [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]], [[ApplicationShell/LeumitDB/05-frontend/management-screens]], [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No standalone route is required. It is reachable inside the authenticated product shell from the Management activity. |
| ActivityBar | `management.activity` / `Management` selected. |
| ExplorerPane | Runtime/Management group node `management.avaticaConnections` labelled `Avatica connections`; node is visible to authenticated users who can view published virtual databases. |
| EditorArea | Surface id `leumitdb.avatica.connection.panel.surface`; renders server status, published VDB rows, connection-profile choices, and JDBC URL examples. |
| SecondarySideBar | Shows the selected JDBC URL explanation, selected VDB publication details, selected profile name, and empty guidance when nothing is selected. |
| Panel | Shows refresh failures, copy feedback history, and Avatica availability diagnostics. |
| OverlayHost/dialog/toast | Copy success/failure is a toast; long refresh/status checks may use OperationDialog; there is no create/edit dialog in this panel. |
| Session prerequisite | `GET /api/leumitdb/me` has succeeded. |
| Role/permission visibility | Same visibility as the Management runtime node; it must not expose IBM i passwords or admin-only saved-state controls. |
| Unauthenticated behavior | Login state only; this panel is not mounted. |
| Unauthorized behavior | Forbidden/unsupported EditorArea state with no URL copy controls. |

### Wireframe

```text
ActivityBar: [Management*]
ExplorerPane: Management
  Runtime
    Avatica connections *
EditorArea: Avatica connections                         [Refresh]
  Status: [Running|Stopped|Unknown]   Endpoint: /avatica
  Published virtual databases
  ┌───────────────┬───────────┬─────────────┐
  │ VDB           │ Status    │ Profile     │
  │ claims-prod   │ Published │ [PROD v]    │
  └───────────────┴───────────┴─────────────┘
  JDBC URL examples
  ┌──────────────────────────────────────────┬────────┐
  │ jdbc:avatica:remote:url=http://host:port/path       │ [Copy] │
  └──────────────────────────────────────────┴────────┘
  Empty: "No published virtual databases are available."
  Loading: skeleton rows under the toolbar.
  Error/forbidden: full-width alert above the table; copy buttons hidden.
SecondarySideBar: selected URL/profile explanation
Panel: command output / diagnostics
Narrow layout: VDB/profile selectors stack above URL cards; URL text wraps inside a horizontal scroll container.
```

### Visual anatomy

- Header slot: title `Avatica connections`, status badge, refresh button.
- Status slot: server availability, endpoint path, last checked time.
- Selection slot: published VDB table and per-row connection-profile selector.
- URL slot: monospace JDBC URL example with visible placeholders for LeumitDB password and no IBM i credential values.
- Feedback slot: inline warning for missing profile/VDB; Panel for backend diagnostics; toast for clipboard result.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `avaticaConnections.open` | Avatica connections | explorer node | plug | ExplorerPane Runtime group | Opens the panel. | Authenticated and permitted. | Hidden/forbidden when unauthorized. | `leumitdb.avatica.connection.panel.open` local shell selection | Enter on node | `data-testid="avaticaConnections.open"` |
| `avaticaConnections.refresh` | Refresh | button | refresh | EditorArea header | Reloads server status, published VDBs, and current user's profiles. | Panel mounted and no refresh pending. | Refresh already running. | `leumitdb.avatica.connection.panel.refresh` -> typed runtime/status and profile APIs | Enter/Space | `data-testid="avaticaConnections.refresh"; aria-label="Refresh Avatica connection data"` |
| `avaticaConnections.vdbTable` | Published virtual databases | table | database | EditorArea body | Selects a VDB row and drives URL examples. | Data loaded. | Loading, forbidden, or empty. | `leumitdb.avatica.connection.panel.selectVdb` local state | Arrow keys, Enter | `data-testid="avaticaConnections.vdbTable"; role="table"` |
| `avaticaConnections.profileSelect` | Connection profile | select | key | VDB row | Selects one of the current user's profile names for URL composition. | At least one profile exists. | No current-user profiles. | `leumitdb.avatica.connection.panel.selectProfile` local state | Alt+Down, arrows | `data-testid="avaticaConnections.profileSelect"` |
| `avaticaConnections.copyJdbcUrl` | Copy JDBC URL | button | copy | URL row/card | Copies the selected example URL with password placeholder, not secrets. | VDB and profile are selected. | Missing VDB/profile or Clipboard unavailable. | `navigator.clipboard.writeText` local UI-only command | Enter/Space | `data-testid="avaticaConnections.copyJdbcUrl"; aria-label="Copy JDBC URL"` |
| `avaticaConnections.empty` | No published virtual databases | empty state | info | EditorArea body | Explains that no URL can be generated. | Loaded list is empty. | N/A. | Display state | N/A | `data-testid="avaticaConnections.empty"` |
| `avaticaConnections.error` | Avatica connection data failed | alert | alert | EditorArea/Panel | Shows safe backend or clipboard failure text. | Failure exists. | Hidden otherwise. | Display state | N/A | `data-testid="avaticaConnections.error"; role="alert"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `management.avaticaConnections.treeNode` | Runtime child node | Avatica connections | plug | shell activity catalog | shell tree node | fixed Management tree order | opens `leumitdb.avatica.connection.panel.surface` | hidden when unavailable |
| `avaticaConnections.vdbTable.name` | VDB name column | VDB | database | published VDB id/name | plain text | sort by VDB name | row selection updates SecondarySideBar | `No published virtual databases are available.` |
| `avaticaConnections.vdbTable.status` | status column | Status | status badge | publication/server status | semantic badge | filter by status when Management filter exists | read-only | neutral `Unknown` when absent |
| `avaticaConnections.vdbTable.profile` | profile column | Profile | key | current-user profile name list | select label | no sort | profile select recomputes URL | `No profiles` disabled state |
| `avaticaConnections.urlList.url` | URL row | JDBC URL | link | selected VDB id/profile name and Avatica URL contract | monospace placeholder URL with `avatica_password={{password}}` | no sort | copy action | `Select a published VDB and profile.` |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `avaticaConnections.copyToast` | `Copy JDBC URL` | `JDBC URL copied` or safe error | Dismiss only | N/A | Auto-dismiss or Escape from toast region | local clipboard command |
| `avaticaConnections.refreshOperation` | slow refresh/status check | `Checking Avatica status` | Cancel when request supports abort | Cancel | Escape/cancel aborts only non-destructive refresh | `leumitdb.avatica.connection.panel.refresh` |
| N/A create/edit/delete | N/A | N/A | This panel does not mutate profiles or VDB publication. | N/A | N/A | Use [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] or publish flows instead. |

### State ownership

| State | Owner |
|---|---|
| Local component state | selected VDB id, selected profile name per VDB row, expanded URL row, clipboard toast state. |
| Shell store state | active `management.activity`, selected `management.avaticaConnections`, SecondarySideBar selection, Panel output target. |
| Server state cache | Avatica server status, published virtual database list, current user's profile names. |
| Backend-saved state | None changed by this panel. |
| Operation/progress state | refresh/status request and clipboard pending state. |
| Generated DTO state | Avatica URL parts from [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] when generated outputs are available; handwritten adapters must match that contract until then. |
| Third-party runtime state | Clipboard API permission/result only. |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open panel | `leumitdb.avatica.connection.panel.open` | `ManagementActivity.selectAvaticaConnections` | local shell selection | none | `ShellSelectionState` | select Management node and render surface | forbidden state |
| Refresh status/data | `leumitdb.avatica.connection.panel.refresh` | `AvaticaConnectionPanel.refresh` | typed Avatica status, published VDB, and connection-profile API adapters from existing contracts | none or current-user context | status + published VDBs + profile summaries | update tables and last checked time | keep previous cache marked stale; Panel alert |
| Select profile | `leumitdb.avatica.connection.panel.selectProfile` | local reducer | local UI-only | profile name | selected profile state | recompute URL example | inline disabled reason if missing |
| Copy URL | `leumitdb.avatica.connection.panel.copyJdbcUrl` | `AvaticaConnectionPanel.copyJdbcUrl` | local Clipboard API | composed URL string | clipboard result | success toast; no secrets logged | safe error toast and Panel entry |

### Validation and security

- Client validation: require selected published VDB id and current-user connection profile name before enabling Copy.
- Backend validation: Avatica runtime remains authoritative for `/avatica/{virtualDatabaseId}/{connectionProfileName}` login and rejects bad URL, bad LeumitDB login, profile not found, or unpublished VDB per [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]].
- Product-rule validation: only current user's profile names may be shown; IBM i username/password values are never rendered or copied.
- Permission/session: same-origin authenticated shell session for UI data calls; external JDBC clients authenticate with LeumitDB username/password in Avatica properties.
- Error-code mapping: map Avatica URL/user-connection failures to safe Panel diagnostics without exposing password, hash, session id, or IBM i credential values.
- SHACL/Jena applicability: N/A. This component composes connection URLs and does not validate semantic graph shapes.
- Logging: copy/refresh logs may include VDB id and profile name only; never `avatica_password`, IBM i password, or password hashes.

### Accessibility

- The published VDB grid uses `role="table"` with named columns and one tabbable action group per row.
- Focus order: explorer node -> Refresh -> VDB table/profile select -> Copy -> SecondarySideBar -> Panel.
- Refresh restores focus to the triggering button; copy keeps focus on Copy and announces toast through an `aria-live="polite"` region.
- Disabled Copy controls expose the reason in `aria-describedby`.
- URL examples have selectable monospace text and do not rely on color alone for status.
- Reduced motion disables loading shimmer; use static skeleton rows.

### Design tokens and styling

- Use SemanticShell spacing tokens `space.2/3/4`, body typography for labels, and monospace style for JDBC examples.
- Status badges use shell semantic variants `success`, `warning`, `danger`, `neutral` with contrast-compliant foreground tokens.
- Dense table rows follow shell compact density; selected rows use shell selected-background and focus-ring tokens.
- Buttons use shell primary/secondary/icon button primitives; Copy icon size is 16px.
- URL cells use shell border, radius, and surface-muted tokens with horizontal overflow on narrow widths.

### Generated files and dependency links

- Generated-file manifest: see [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel#Required generated files manifest — 2026-05-20]].
- Direct dependency: [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]; if URL parts change, update the URL formatter, examples, tests, and this panel together.
- Direct dependency: [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]; if profile resolution/auth semantics change, update disabled reasons and backend error mapping.

### Acceptance criteria

- [ ] Authenticated users can reach the panel from Management without a second shell frame.
- [ ] Refresh, status, published VDB list, profile selection, Copy, loading, empty, error, and forbidden states are visible and test-selectable.
- [ ] JDBC examples include VDB id and profile name but never IBM i passwords or actual LeumitDB passwords.
- [ ] Copy is disabled until a published VDB and profile are selected and announces success/failure accessibly.
- [ ] SecondarySideBar and Panel receive the selected URL details and diagnostics.
- [ ] Generated-contract dependency changes are reflected in this spec and URL tests.

### Verification steps

- Manual: log in, open `Management -> Runtime -> Avatica connections`, refresh, select profile, copy URL, and inspect that no secret appears.
- Component: render loading, empty, success, stale refresh, clipboard failure, and forbidden states.
- Contract: validate URL examples against [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]].
- E2E: when the packet includes runtime data, verify a copied URL follows the documented Avatica template; otherwise mark runtime connection out of scope in packet evidence.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-081`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.avatica.connection.panel.open` | Avatica Connection Panel | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.avatica.connection.panel.open` | `data-testid="leumitdb.avatica.connection.panel.open"; aria-label="Open Avatica Connection Panel"` |
| `leumitdb.avatica.connection.panel.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.avatica.connection.panel.refresh` | `data-testid="leumitdb.avatica.connection.panel.refresh"` |
| `leumitdb.avatica.connection.panel.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.avatica.connection.panel.filter.local` | `data-testid="leumitdb.avatica.connection.panel.search"` |
| `leumitdb.avatica.connection.panel.list` | Avatica Connection Panel list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.avatica.connection.panel.select` | `data-testid="leumitdb.avatica.connection.panel.list"; role="tree" or role="table"` |
| `leumitdb.avatica.connection.panel.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.avatica.connection.panel.apply` | `data-testid="leumitdb.avatica.connection.panel.primary"` |
| `leumitdb.avatica.connection.panel.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.avatica.connection.panel.select` | `data-testid="leumitdb.avatica.connection.panel.details"` |
| `leumitdb.avatica.connection.panel.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.avatica.connection.panel.cancel` | `data-testid="leumitdb.avatica.connection.panel.cancel"` |
| `leumitdb.avatica.connection.panel.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.avatica.connection.panel.submit` | `data-testid="leumitdb.avatica.connection.panel.submit"` |
| `leumitdb.avatica.connection.panel.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.avatica.connection.panel.error"; role="alert"` |
| `leumitdb.avatica.connection.panel.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.avatica.connection.panel.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel.md` plus row `IRT-081` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-081`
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
| GF-IRT-081-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
