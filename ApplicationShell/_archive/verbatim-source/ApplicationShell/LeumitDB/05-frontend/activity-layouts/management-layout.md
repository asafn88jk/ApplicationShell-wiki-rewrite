---
id: leumitdb-management-layout
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/LeumitDB/03-architecture/virtual-database-server.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel.md
  - ApplicationShell/LeumitDB/05-frontend/form-details-bindings.md
testingDeps:
  - SemanticShell shell components implemented
  - embedded Avatica server implemented
  - management backend endpoints implemented
  - at least one compiled virtual database exists
---

# Management Activity Layout

## Purpose

Manage LeumitDB runtime/server exposure, published virtual database activation, JDBC URL preview, and manual saved states.

User Management is not part of this activity. User Management is a first-class SemanticShell TopBar/OverlayHost surface; see [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]].

## ActivityBar

```text
id: management.activity
label: Management
icon: server/control icon
```

Default selection: `serverInstance`.

## ExplorerPane

```text
Runtime
  serverInstance          label: Server instance
  avaticaConnections      label: Avatica connections
Saved state
  savedState              label: Saved states
```

Rules:

- no dashboard/card grid in current scope;
- runtime status appears inside `serverInstance.form` or Panel, not as a separate status explorer node;
- settings do not appear here;
- user management does not appear here;
- capability nodes are hidden or explicit unsupported states when backend capability is absent.

## EditorArea

```text
serverInstance -> serverInstance.form -> form-details
avaticaConnections -> avaticaConnections.panel -> Avatica/JDBC panel
savedState -> savedState.form -> form-details
```

### serverInstance.form

Sections:

```text
server status
published virtual database selector
connection profile selector for JDBC URL preview
effective JDBC URL preview
copy JDBC URL button
start/stop controls
last operation summary
```

Toolbar commands:

```text
Start server -> startAvaticaServer
Stop server -> stopAvaticaServer
Activate compiled virtual database -> activateCompiledSchema
Copy JDBC URL -> copyEffectiveJdbcUrl
Refresh -> refreshManagementRuntime
```

### avaticaConnections.panel

Shows Avatica endpoint/JDBC URL details, host/port/TLS/schema explanation, active runtime profile, and diagnostics for failed runtime operations.

### savedState.form

Sections:

```text
name
timestamp
summary
restore target
```

Toolbar commands:

```text
Restore -> restoreState
Delete -> deleteSavedState
```

## SecondarySideBar

Contextual details:

| Active node | Secondary selection | Sidebar content |
|---|---|---|
| `serverInstance` | selected field/control | field help, validation detail, effective JDBC URL explanation, runtime status detail. |
| `avaticaConnections` | selected URL/connection row | URL breakdown, host/port/TLS/schema explanation, copy target. |
| `savedState` | selected saved state/restore field | restore target, timestamp, validation and risk copy. |
| any | no secondary selection | concise empty guidance. |

## Panel

Required tabs:

| Panel tab id | Label | Required content |
|---|---|---|
| `management.panel.commandFeedback` | Command Feedback | Last Management runtime/saved-state command result. |
| `management.panel.runtimeLog` | Runtime Log | Avatica/server start-stop/activate/restore operation summaries. |
| `management.panel.diagnostics` | Diagnostics | Safe diagnostics for failed runtime/JDBC/Avatica operations. |

A visually empty black-hole panel is non-compliant. Panel may collapse only when the activity contributes no tabs by spec; this activity must contribute runtime feedback tabs.

## OverlayHost

Uses:

```text
OperationDialog for long-running start/stop/activate/restore operations
AlertDialog/confirm dialog for restoreState/deleteSavedState
Settings Surface from shell; not a Management node
```

## Loading/error states

```text
loading status -> serverInstance editor skeleton
unsupported runtime backend -> explicit unsupported state
failed runtime command -> OperationDialog terminal failure + Panel diagnostics
no saved states -> savedState.form empty state with create/restore guidance if supported
```

## Complete UI component specification — 2026-05-20

### Component identity

| Item | Value |
|---|---|
| Component name | `ManagementActivity` |
| Component type | shell activity layout |
| Atomic Design level | template |
| Owner/status | LeumitDB / draft |
| Consumed contracts/specs | [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]], [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]], [[ApplicationShell/SemanticShell/05-frontend/shell-frame]] |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No standalone route required in v1. |
| ActivityBar | `management.activity` labelled `Management`. |
| ExplorerPane | Runtime and Saved state groups only; no Users node. |
| EditorArea | Renders server instance, Avatica, or saved-state surfaces. |
| SecondarySideBar | Contextual runtime/JDBC/saved-state detail. |
| Panel | Command Feedback, Runtime Log, Diagnostics. |
| OverlayHost | Runtime operations and confirmations. |
| Role visibility | Authenticated users with management runtime permission; product-specific permission may hide some nodes. |

### Wireframe

```text
ActivityBar: [Management*]
ExplorerPane: Management
  Runtime
    Server instance *
    Avatica connections
  Saved state
    Saved states
EditorArea: Server instance
  Toolbar: [Refresh] [Start] [Stop] [Activate compiled VDB] [Copy JDBC URL]
  Body: status, active profile, published VDB, effective JDBC URL, operation summary
SecondarySideBar: selected runtime/JDBC/saved-state detail
Panel: [Command Feedback] [Runtime Log] [Diagnostics]
```

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `management.activity.open` | Management | activity button | settings/server | ActivityBar | Activates Management and selects `serverInstance`. | authenticated and permitted. | hidden/disabled by permission. | local shell selection | Enter/Space | `aria-label="Management"` |
| `management.serverInstance.open` | Server instance | explorer node | server | ExplorerPane Runtime | Opens server instance form. | runtime backend available. | unsupported backend. | local selection | Enter | `data-testid="management.serverInstance.open"` |
| `management.avaticaConnections.open` | Avatica connections | explorer node | plug | ExplorerPane Runtime | Opens Avatica/JDBC panel. | runtime backend available. | unsupported backend. | local selection | Enter | `data-testid="management.avaticaConnections.open"` |
| `management.savedState.open` | Saved states | explorer node | archive | ExplorerPane Saved state | Opens saved-state surface. | saved-state backend available. | unsupported backend. | local selection | Enter | `data-testid="management.savedState.open"` |
| `management.refresh` | Refresh | button | refresh | Editor toolbar | Refreshes current management surface. | surface loaded. | pending refresh. | management refresh API | Enter/Space | `data-testid="management.refresh"` |
| `management.copyJdbcUrl` | Copy JDBC URL | button | copy | serverInstance toolbar/body | Copies effective JDBC URL. | URL available. | no active runtime/profile. | clipboard/local | Enter/Space | `data-testid="management.copyJdbcUrl"` |

### Acceptance criteria

- [ ] Management default selection is `serverInstance`.
- [ ] Management contains no `management.users` node and no User Management surface.
- [ ] Runtime and saved-state nodes render declared surfaces or explicit unsupported states.
- [ ] Panel has command feedback/runtime/diagnostics content.
- [ ] SecondarySideBar is contextual and not a black void.

### Visual anatomy

| Region | Required content |
|---|---|
| ActivityBar | Management button selected when active. |
| ExplorerPane | Runtime and Saved state groups, with `serverInstance` default. |
| EditorArea | Server instance form, Avatica/JDBC panel, or saved-state form. |
| SecondarySideBar | Field, URL, runtime, or saved-state details. |
| Panel | Command Feedback, Runtime Log, Diagnostics. |
| OverlayHost | Long-running operation and confirmation dialogs. |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `management.tree.runtime` | group | Runtime | server | capability registry | shell tree group | fixed order | expand/collapse | hidden only when no runtime capability exists |
| `management.tree.serverInstance` | leaf | Server instance | server | runtime availability | shell node with status hint | fixed | opens `serverInstance.form` | unsupported state if backend unavailable |
| `management.tree.avaticaConnections` | leaf | Avatica connections | plug | Avatica availability | shell node | fixed | opens Avatica/JDBC panel | unsupported state if backend unavailable |
| `management.tree.savedState` | leaf | Saved states | archive | saved-state availability | shell node | fixed | opens `savedState.form` | empty state when none exist |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `management.runtimeOperation` | Start/Stop/Activate/Restore | operation-specific title | Progress, logs, terminal close | progress region or safe close button | Blocks close only when command contract requires it | operation overlay contract |
| `management.restoreConfirm` | Restore | Restore saved state | Cancel, Restore | Cancel | Escape cancels | `restoreState` |
| `management.deleteSavedStateConfirm` | Delete | Delete saved state | Cancel, Delete | Cancel | Escape cancels | `deleteSavedState` |

### State ownership

| State | Owner |
|---|---|
| Active activity/node | SemanticShell shell store. |
| Runtime server status | LeumitDB management backend adapter. |
| Effective JDBC URL preview | LeumitDB Avatica/runtime adapter. |
| Saved states | LeumitDB saved-state backend service. |
| Operation progress | OverlayHost and Panel logs. |

### Command/API map

| UI command | Backend/API | Success behavior | Failure behavior |
|---|---|---|---|
| `management.refresh` | management refresh endpoints | Current surface refreshes | Diagnostics panel receives safe error |
| `startAvaticaServer` | server start endpoint | Runtime status becomes running after backend confirmation | Operation overlay terminal failure |
| `stopAvaticaServer` | server stop endpoint | Runtime status becomes stopped after backend confirmation | Operation overlay terminal failure |
| `activateCompiledSchema` | activation endpoint | Effective JDBC URL and active VDB update | Field and operation error shown |
| `restoreState` | saved-state restore endpoint | Restored state becomes active after backend confirmation | Confirmation remains with safe error |
| `deleteSavedState` | saved-state delete endpoint | Saved state disappears after backend confirmation | Confirmation remains with safe error |

### Validation and security

| Concern | Required behavior |
|---|---|
| Authorization | Frontend hides or disables controls based on permissions; backend enforces every command. |
| User management boundary | Management does not include user CRUD, user roles, password reset, or Users node. |
| Secret handling | JDBC/IBM i/saved-state diagnostics never expose passwords, session tokens, or raw credentials. |
| Runtime truth | Successful UI state requires backend confirmation. |

### Accessibility

| Requirement | Required behavior |
|---|---|
| ActivityBar | Management button has accessible name and selected state. |
| ExplorerPane | Runtime/Saved state tree groups are keyboard reachable. |
| Editor toolbar | Buttons expose label and disabled reason. |
| SecondarySideBar | Empty state is textual and meaningful. |
| Panel | Tabs are keyboard navigable and never blank when required. |
| Overlays | Dialog semantics, focus trap, Escape handling, and focus return. |

### Design tokens and styling

| Token/primitive | Required use |
|---|---|
| Shell layout | SemanticShell slots own layout; product code contributes surfaces only. |
| Buttons | Shell Button variants. |
| Forms | Shell form-details primitives. |
| Status | Semantic status tokens. |
| Panel | Shell panel tab tokens. |

### Generated files and dependency links

| Generated file or dependency | Required link |
|---|---|
| Management screens | [[ApplicationShell/LeumitDB/05-frontend/management-screens]] |
| Avatica panel | [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] |
| Form details | [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]] |
| Shell frame | [[ApplicationShell/SemanticShell/05-frontend/shell-frame]] |
| User Management boundary | [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] |

### Verification steps

1. Activate Management and verify `serverInstance` is default.
2. Confirm ExplorerPane contains Runtime and Saved state only, with no Users node.
3. Trigger each runtime/saved-state surface and verify EditorArea, SecondarySideBar, and Panel content.
4. Trigger operation failure and verify OverlayHost plus Diagnostics content.
5. Inspect implementation boundaries and verify shell slots own layout.

## Required generated files manifest — 2026-05-20

| Required implementation file | Owner | Depends on | Changes when |
|---|---|---|---|
| `client/leumitdb/management/ManagementActivity.tsx` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]], [[ApplicationShell/LeumitDB/05-frontend/management-screens]] | Activity tree, default node, shell-region binding, or panel contribution changes. |
| `client/leumitdb/management/ServerInstanceSurface.tsx` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]] | Server instance controls or effective JDBC URL requirements change. |
| `client/leumitdb/management/SavedStateSurface.tsx` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]] | Saved-state restore/delete requirements change. |
| `client/leumitdb/management/ManagementPanelContributions.tsx` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]], [[ApplicationShell/SemanticShell/05-frontend/shell-frame]] | Panel tab IDs, labels, or diagnostics requirements change. |
