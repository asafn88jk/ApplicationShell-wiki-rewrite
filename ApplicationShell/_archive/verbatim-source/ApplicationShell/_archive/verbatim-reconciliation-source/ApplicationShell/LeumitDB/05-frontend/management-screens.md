---
id: leumitdb-management-screens
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md
  - ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel.md
  - ApplicationShell/LeumitDB/05-frontend/form-details-bindings.md
testingDeps:
  - management backend endpoints implemented
  - SemanticShell panel/secondary surfaces implemented
---

# Management Screens

Activity id: `management.activity`.

Management screens cover LeumitDB runtime/server, Avatica/JDBC details, and saved states. They do not cover user management. User Management is a first-class SemanticShell shell component opened from TopBar; see [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]].

## Tree shape

```text
Runtime
  serverInstance
  avaticaConnections
Saved state
  savedState
```

## Editor surface sets

```text
serverInstance -> serverInstance.form -> form-details
avaticaConnections -> avaticaConnections.panel -> Avatica/JDBC panel
savedState -> savedState.form -> form-details
```

## Required regions

| Region | Required behavior |
|---|---|
| ActivityBar | Management button activates `management.activity`. |
| ExplorerPane | Runtime/Saved state tree only; no Users node. |
| EditorArea | Server instance, Avatica/JDBC, or saved-state screen. |
| SecondarySideBar | Runtime/JDBC/saved-state selected detail or empty guidance. |
| Panel | Command Feedback, Runtime Log, Diagnostics. |
| OverlayHost | Long operation dialogs and destructive confirmations. |

## Wireframe

```text
ActivityBar: [Connections] [Metadata] [Virtual DBs] [Function Packs] [Management*]
ExplorerPane: Management
  Runtime
    Server instance *
    Avatica connections
  Saved state
    Saved states
EditorArea: Server instance
  Toolbar: [Refresh] [Start] [Stop] [Activate compiled VDB] [Copy JDBC URL]
  Body: status, published VDB selector, profile selector, effective JDBC URL, last operation
SecondarySideBar: selected field/URL/runtime/saved-state detail or empty guidance
Panel: [Command Feedback] [Runtime Log] [Diagnostics]
```

## Visual anatomy

- Activity shell slots are owned by SemanticShell.
- LeumitDB contributes activity id, runtime/saved-state tree nodes, surface bindings, and commands.
- Panel and OverlayHost are shared management feedback channels and must not be duplicated inside detached components.
- User Management is absent from the Management tree.

## Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `management.activity.open` | Management | activity button | server/settings | ActivityBar | Opens Management with `serverInstance` selected. | authenticated and permitted. | hidden/disabled when unauthorized. | shell activity selection | Enter/Space | `aria-label="Management"` |
| `management.serverInstance.open` | Server instance | tree node | server | ExplorerPane Runtime | Opens server instance surface. | runtime backend available. | unsupported backend. | shell node selection | Enter | `data-testid="management.serverInstance.open"` |
| `management.avaticaConnections.open` | Avatica connections | tree node | plug | ExplorerPane Runtime | Opens Avatica/JDBC panel. | Avatica backend available. | unsupported backend. | shell node selection | Enter | `data-testid="management.avaticaConnections.open"` |
| `management.savedState.open` | Saved states | tree node | archive | ExplorerPane Saved state | Opens saved-state surface. | saved-state backend available. | unsupported backend. | shell node selection | Enter | `data-testid="management.savedState.open"` |
| `management.startServer` | Start server | button/menu item | play | serverInstance toolbar/context | Starts Avatica server. | stopped and permitted. | already running/pending/unauthorized. | `startAvaticaServer` | Enter/Space | `data-testid="management.startServer"` |
| `management.stopServer` | Stop server | button/menu item | stop | serverInstance toolbar/context | Stops Avatica server. | running and permitted. | not running/pending/unauthorized. | `stopAvaticaServer` | Enter/Space | `data-testid="management.stopServer"` |
| `management.activateCompiledSchema` | Activate compiled VDB | button/menu item | upload/play | serverInstance toolbar | Activates selected compiled virtual database. | compiled VDB selected and server reachable. | no compiled VDB/server unavailable. | `activateCompiledSchema` | Enter/Space | `data-testid="management.activateCompiledSchema"` |
| `management.restoreState` | Restore | destructive/primary action | restore | savedState surface | Opens restore confirmation. | saved state selected and permitted. | no saved state/unauthorized. | `restoreState` | Enter/Space | `data-testid="management.restoreState"` |

## Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `management.tree.runtime` | group | Runtime | server | capability registry | shell tree group | fixed order | expand/collapse | hidden if no runtime capabilities visible |
| `management.tree.serverInstance` | leaf | Server instance | server | runtime availability | shell tree node + status badge | fixed | opens `serverInstance.form` | unsupported state if unavailable |
| `management.tree.avaticaConnections` | leaf | Avatica connections | plug | Avatica availability | shell tree node | fixed | opens Avatica panel | unsupported state if unavailable |
| `management.tree.savedState` | group/leaf | Saved states | archive | saved-state availability | shell tree node | optional sort by timestamp in child list | opens `savedState.form` | empty state if none |

## Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `management.runtimeOperation` | start/stop/activate/restore | operation-specific | Progress, logs, terminal close | progress/cancel according to policy | blocked while running when required | operation overlay contract |
| `management.restoreConfirm` | Restore saved state | Restore saved state? | Cancel, Restore | Cancel | Escape cancels | `restoreState` |
| `management.deleteSavedStateConfirm` | Delete saved state | Delete saved state? | Cancel, Delete | Cancel | Escape cancels | `deleteSavedState` |

## State ownership

| State | Owner |
|---|---|
| Active activity/node | SemanticShell shell store. |
| Runtime status cache | LeumitDB management backend adapter. |
| Effective JDBC URL preview | LeumitDB runtime/Avatica adapter, rendered by shell form/panel. |
| Saved-state data | LeumitDB backend saved-state service. |
| Operation progress | OverlayHost/OperationDialog and Panel logs. |

## Acceptance criteria

- [ ] Management activity appears only after authentication and uses shell regions.
- [ ] Default node is `serverInstance`.
- [ ] There is no Users/User Management node in Management.
- [ ] Runtime and saved-state screens render concrete surfaces or explicit unsupported states.
- [ ] Panel and SecondarySideBar have meaningful content/guidance.
- [ ] Operation dialogs and confirmations use OverlayHost.

## Verification steps

- Component: render Management with runtime available/unavailable and saved states present/empty.
- Component/browser: activating Management selects serverInstance.
- Component/browser: assert no `management.users` node exists.
- Component/browser: operation failures appear in OperationDialog and Panel Diagnostics.
- Visual QA: capture Management default screen with Panel and SecondarySideBar visible.

## Complete UI component specification — 2026-05-20

### Component identity

| Item | Value |
|---|---|
| Component name | `LeumitDBManagementScreens` |
| Component type | product activity screen set |
| Atomic Design level | template |
| Owner/status | LeumitDB / draft |
| Consuming component specs | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]], [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]], [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]] |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No standalone product route. |
| ActivityBar | `management.activity` opens Management. |
| ExplorerPane | Runtime and Saved state groups only; no Users node. |
| EditorArea | Server instance, Avatica/JDBC, or saved-state screen. |
| SecondarySideBar | Runtime/JDBC/saved-state detail or clear empty guidance. |
| Panel | Command Feedback, Runtime Log, Diagnostics. |
| OverlayHost | Operation dialogs and destructive confirmations. |
| Role visibility | Authenticated product user with runtime/saved-state permissions. |

### Wireframe

```text
ActivityBar: [Connections] [Metadata] [Virtual DBs] [Function Packs] [Management*]
ExplorerPane: Management
  Runtime
    Server instance *
    Avatica connections
  Saved state
    Saved states
EditorArea: Server instance
  Toolbar: [Refresh] [Start] [Stop] [Activate compiled VDB] [Copy JDBC URL]
  Body: status, published VDB selector, connection profile selector, effective JDBC URL
SecondarySideBar: selected runtime/JDBC/saved-state detail or empty guidance
Panel: [Command Feedback] [Runtime Log] [Diagnostics]
```

### Visual anatomy

| Region | Required content |
|---|---|
| ActivityBar | Management button selected when active. |
| ExplorerPane | Two groups: Runtime and Saved state. |
| EditorArea | One selected management surface at a time. |
| SecondarySideBar | Contextual details tied to selected field, URL, runtime row, or saved state. |
| Panel | Operation feedback and diagnostics with non-empty guidance. |
| OverlayHost | Operation progress and confirmation overlays. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `management.activity.open` | Management | activity button | server/settings | ActivityBar | Opens Management with `serverInstance` selected. | Authenticated and permitted. | Hidden or disabled when unauthorized. | shell activity selection | Enter/Space | `aria-label="Management"` |
| `management.serverInstance.open` | Server instance | tree node | server | ExplorerPane Runtime | Opens server instance screen. | Runtime backend available. | Unsupported backend. | shell node selection | Enter | `data-testid="management.serverInstance.open"` |
| `management.avaticaConnections.open` | Avatica connections | tree node | plug | ExplorerPane Runtime | Opens Avatica/JDBC screen. | Avatica backend available. | Unsupported backend. | shell node selection | Enter | `data-testid="management.avaticaConnections.open"` |
| `management.savedState.open` | Saved states | tree node | archive | ExplorerPane Saved state | Opens saved-state screen. | Saved-state backend available. | Unsupported backend. | shell node selection | Enter | `data-testid="management.savedState.open"` |
| `management.startServer` | Start server | button/menu item | play | serverInstance toolbar | Starts Avatica server. | Server stopped and permitted. | Running, pending, or unauthorized. | `startAvaticaServer` | Enter/Space | `data-testid="management.startServer"` |
| `management.stopServer` | Stop server | button/menu item | stop | serverInstance toolbar | Stops Avatica server. | Server running and permitted. | Stopped, pending, or unauthorized. | `stopAvaticaServer` | Enter/Space | `data-testid="management.stopServer"` |
| `management.activateCompiledSchema` | Activate compiled VDB | button/menu item | upload/play | serverInstance toolbar | Activates selected compiled virtual database. | Compiled VDB selected and server reachable. | No compiled VDB or server unavailable. | `activateCompiledSchema` | Enter/Space | `data-testid="management.activateCompiledSchema"` |
| `management.copyJdbcUrl` | Copy JDBC URL | button | copy | serverInstance toolbar/body | Copies effective JDBC URL. | URL available. | No selected runtime profile. | clipboard/local | Enter/Space | `data-testid="management.copyJdbcUrl"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `management.tree.runtime` | group | Runtime | server | capability registry | shell tree group | fixed order | expand/collapse | hidden only when no runtime nodes visible |
| `management.tree.serverInstance` | leaf | Server instance | server | runtime availability | shell tree node with status badge when available | fixed | opens server instance screen | unsupported state if unavailable |
| `management.tree.avaticaConnections` | leaf | Avatica connections | plug | Avatica availability | shell tree node | fixed | opens Avatica/JDBC screen | unsupported state if unavailable |
| `management.tree.savedState` | leaf | Saved states | archive | saved-state availability | shell tree node | fixed | opens saved-state screen | empty state if none |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `management.runtimeOperation` | start/stop/activate/restore | operation-specific title | Progress, operation summary, terminal close | progress region or safe close button | Blocks close only when command contract requires it | operation overlay contract |
| `management.restoreConfirm` | Restore saved state | Restore saved state | Cancel, Restore | Cancel | Escape cancels | `restoreState` |
| `management.deleteSavedStateConfirm` | Delete saved state | Delete saved state | Cancel, Delete | Cancel | Escape cancels | `deleteSavedState` |

### State ownership

| State | Owner |
|---|---|
| Active management node | SemanticShell shell selection store. |
| Runtime status | LeumitDB management backend adapter. |
| Effective JDBC URL | LeumitDB Avatica/runtime adapter. |
| Saved states | LeumitDB saved-state backend service. |
| Operation feedback | OverlayHost plus Management Panel tabs. |

### Command/API map

| UI command | Backend/API | Success behavior | Failure behavior |
|---|---|---|---|
| `management.refresh` | management runtime/saved-state refresh endpoints | Current screen data refreshes | Panel Diagnostics shows safe error |
| `startAvaticaServer` | management server start endpoint | Server status updates and Panel logs result | Operation overlay terminal failure and diagnostics |
| `stopAvaticaServer` | management server stop endpoint | Server status updates and Panel logs result | Operation overlay terminal failure and diagnostics |
| `activateCompiledSchema` | activation endpoint | Active compiled VDB and JDBC preview update | Field/operation error with no stale activation claim |
| `restoreState` | saved-state restore endpoint | Target state updates after backend success | Destructive confirmation remains with safe error |
| `deleteSavedState` | saved-state delete endpoint | Row/list removes deleted state | Confirmation remains with safe error |

### Validation and security

| Concern | Required behavior |
|---|---|
| Authorization | Backend enforces runtime and saved-state permissions; frontend hides or disables unauthorized controls. |
| User management boundary | No user CRUD, role changes, password reset, or Users node exists in LeumitDB Management. |
| Secret handling | JDBC, IBM i, and saved-state diagnostics never expose passwords or session secrets. |
| Runtime status truth | UI reflects backend-confirmed runtime state, not optimistic success without verification. |

### Accessibility

| Requirement | Required behavior |
|---|---|
| Activity button | Accessible name `Management`; selected state exposed. |
| Tree | Runtime/Saved state groups and leaves keyboard reachable. |
| Toolbar | Buttons have labels and disabled reasons. |
| Panel | Tabs keyboard navigable and contain non-empty guidance. |
| Overlays | Dialog title/description, focus trap, Escape handling, and focus return. |

### Design tokens and styling

| Token/primitive | Required use |
|---|---|
| Layout | Shell slots from SemanticShell; no product-owned absolute positioning. |
| Buttons | Shell Button variants. |
| Forms | Shell form-details primitives. |
| Status | Semantic status tokens for running/stopped/error. |
| Panel | Shell panel tab tokens. |

### Generated files and dependency links

| Generated file or dependency | Required link |
|---|---|
| Layout spec | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]] |
| Avatica panel | [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] |
| Form bindings | [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]] |
| Shell frame | [[ApplicationShell/SemanticShell/05-frontend/shell-frame]] |
| User Management boundary | [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] |

### Acceptance criteria

- [ ] Management activity appears only after authentication and uses shell regions.
- [ ] Default node is `serverInstance`.
- [ ] There is no Users/User Management node in Management.
- [ ] Runtime and saved-state screens render concrete surfaces or explicit unsupported states.
- [ ] Panel and SecondarySideBar have meaningful content/guidance.
- [ ] Operation dialogs and confirmations use OverlayHost.

### Verification steps

1. Render Management with runtime available and verify `serverInstance` is selected by default.
2. Render Management with runtime unavailable and verify unsupported states replace blank regions.
3. Assert no `management.users` node or user-management screen is registered by LeumitDB.
4. Trigger a runtime failure and verify OperationDialog plus Panel Diagnostics show safe error detail.
5. Verify shell slots remain responsible for layout, focus order, and panel behavior.

## Required generated files manifest — 2026-05-20

| Required implementation file | Owner | Depends on | Changes when |
|---|---|---|---|
| `client/leumitdb/management/ManagementContribution.ts` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/management-screens]], [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]] | Management activity/tree registration changes. |
| `client/leumitdb/management/RuntimeScreens.tsx` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/management-screens]], [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] | Runtime or Avatica screen requirements change. |
| `client/leumitdb/management/SavedStateScreens.tsx` | LeumitDB | [[ApplicationShell/LeumitDB/05-frontend/management-screens]] | Saved-state screen requirements change. |
