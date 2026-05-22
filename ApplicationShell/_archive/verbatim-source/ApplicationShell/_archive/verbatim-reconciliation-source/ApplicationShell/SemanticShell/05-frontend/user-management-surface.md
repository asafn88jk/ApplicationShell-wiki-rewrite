---
id: shell-user-management-surface
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/user-management-model.md
  - ApplicationShell/SemanticShell/04-contracts/user-management-contract.md
  - ApplicationShell/SemanticShell/05-frontend/components/top-bar.md
  - ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu.md
testingDeps:
  - shell user-management backend contract available
  - OverlayHost stack implemented
  - shell Tabs, DataTable, DropdownMenu, Dialog, AlertDialog primitives implemented
---

# Shell User Management Surface

## Purpose

Define the first-class SemanticShell User Management UI. This surface is opened from the right side of TopBar by an admin-only user icon. It uses the same OverlayHost/modal infrastructure as Settings, shadcn/TanStack-style DataTable behavior for users, and dropdown/context row actions.

This is not a LeumitDB contribution.

## Complete UI component specification — 2026-05-20

This binding section is the complete implementation-ready UI component specification for the first-class shell User Management surface. It is shell-owned backend and frontend machinery, not a LeumitDB contribution.

### Component identity

| Item | Value |
|---|---|
| Component name | `ShellUserManagementSurface` |
| Component type | shell overlay surface with built-in Users tab |
| Atomic Design level | organism/surface |
| Owner/status | SemanticShell / draft |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/components/top-bar]], [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]], [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table]], [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu]] |
| Backend contracts | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] |
| Explicit non-owner | LeumitDB does not own, render, or register base user management. |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | No product route. Overlay open state is shell-owned. |
| ActivityBar | No activity. No user-management icon in ActivityBar. |
| TopBar | Far-right admin-only user/users icon opens the surface. |
| ExplorerPane | No ExplorerPane node. |
| EditorArea | No editor document. Surface is hosted by OverlayHost. |
| SecondarySideBar | No shell side bar dependency. Detail may render inside the overlay surface. |
| Panel | No required Panel tab. Operation feedback is inside the overlay unless a separate audit spec declares otherwise. |
| OverlayHost | Owns modal stack, focus trap, scrim, nested dialogs, and focus return. |
| Role visibility | Visible only to principals with `shell.users.manage`. |

### Wireframe

```text
TopBar utility cluster                                                [Manage users]

OverlayHost scrim
┌──────────────────────────────────────────────────────────────────────────────┐
│ User management                                                  [Close]     │
│ Manage shell users and access administration without exposing passwords.      │
├──────────────────────────────────────────────────────────────────────────────┤
│ [Users] [Product access tabs when contributed] [Audit when implemented]      │
├──────────────────────────────────────────────────────────────────────────────┤
│ [Search users____________________] [Status ▾] [Role ▾] [Columns ▾] [New user]│
│                                                                              │
│ ┌──────────────────────────────────────────────────────────────────────────┐ │
│ │ □ Username         Admin        Status       Last operation        ⋯      │ │
│ │ □ admin            Yes          Enabled      Password reset OK     ⋯      │ │
│ │ □ analyst          No           Enabled      Created by admin      ⋯      │ │
│ │ □ disabled.user    No           Disabled     Disabled by admin     ⋯      │ │
│ └──────────────────────────────────────────────────────────────────────────┘ │
│ 0 of 3 rows selected.                                      [Previous] [Next] │
├──────────────────────────────────────────────────────────────────────────────┤
│ Safe status and validation summary. Password values never re-render here.     │
└──────────────────────────────────────────────────────────────────────────────┘

Row ellipsis menu:
  Actions
    Copy user ID
    View user details
    Enable user / Disable user
    Make administrator / Remove administrator
    Reset password
    Delete user
```

### Visual anatomy

| Region | Required content |
|---|---|
| TopBar affordance | Icon-only admin button with accessible label `Manage users`, positioned in the right utility cluster before or near Settings according to TopBar ordering. |
| Overlay shell | Same shell modal container, radius, scrim, and focus behavior as Settings. |
| Header | Title `User management`, concise description, Close button. |
| Tabs row | shadcn Tabs wrapper; built-in `Users` tab first; contributed product tabs after built-in tabs. |
| Users toolbar | Search, Status filter, Role filter, Columns menu, New user primary button. |
| Users DataTable | shadcn/TanStack DataTable wrapper with selectable rows, sortable/filterable columns, row actions menu, empty/loading/error states. |
| Footer/status | Last refresh, selected-row count, safe operation feedback, validation summary. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `topbar.userManagement.open` | Manage users | icon button | user/users | TopBar far right utility cluster | Opens User Management overlay. | Principal has `shell.users.manage`. | Hidden for non-admin; disabled only during shell bootstrap. | `shell.userManagement.open` | Enter/Space | `aria-label="Manage users"`; `data-testid="topbar.userManagement.open"` |
| `shell.userManagement.close` | Close | button | x | Overlay header | Closes overlay and restores focus to TopBar icon. | Overlay open and no blocking mutation. | Active blocking mutation. | `shell.userManagement.close` | Enter/Space/Escape | `aria-label="Close user management"`; `data-testid="shell.userManagement.close"` |
| `shell.userManagement.tabs` | User management tabs | tabs | none | Below overlay header | Switches Users and contributed tabs. | At least one tab visible. | Disabled tab includes reason text. | local tab state | Arrow keys, Home/End, Enter/Space | `data-testid="shell.userManagement.tabs"` |
| `users.search` | Search users | text input | search | Users toolbar | Filters username/id according to table mode. | Users data loaded or stale cache visible. | Initial loading. | local filter or `GET /api/semantic-shell/users` query | Type to filter; Escape clears | `aria-label="Search users"`; `data-testid="users.search"` |
| `users.statusFilter` | Status | select/dropdown | filter | Users toolbar | Filters All states, Enabled, Disabled. | Users data loaded. | Initial loading. | local filter or list query | Standard select keys | `data-testid="users.statusFilter"` |
| `users.roleFilter` | Role | select/dropdown | shield | Users toolbar | Filters All access levels, Admin, Standard user. | Users data loaded. | Initial loading. | local filter or list query | Standard select keys | `data-testid="users.roleFilter"` |
| `users.columns` | Columns | dropdown menu | columns | Users toolbar | Toggles optional DataTable columns. | Optional columns exist. | Hidden when no optional columns exist. | local table state | Dropdown keyboard | `data-testid="users.columns"` |
| `users.newUser` | New user | primary button | plus/user | Users toolbar | Opens create-user dialog. | Admin permission and backend available. | Backend unavailable or mutation pending. | `POST /api/semantic-shell/users` via dialog submit | Enter/Space | `data-testid="users.newUser"` |
| `users.row.actions` | Open user actions | icon menu button | ellipsis | DataTable actions cell | Opens row DropdownMenu. | Row is loaded and not stale-deleted. | Row unavailable. | local menu open | Enter/Space; arrow keys in menu | `aria-label="Open actions for user"`; `data-testid="users.row.actions"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `users.table` | select | Checkbox | checkbox | row selection state | checkbox cell | no sort/filter | Select row; selected count updates | Header checkbox unchecked when no rows |
| `users.table` | username | Username | user | `username`, `id` | Primary username with truncated id subtext and copy menu action | Sort and text filter | Row detail selection | Empty state says no users match filters |
| `users.table` | admin | Admin | shield | `admin` | Yes/No badge | Sort and role filter | Row action may change value | Empty badge state renders No |
| `users.table` | enabled | Status | status | `enabled` | Enabled/Disabled status badge | Sort and status filter | Row action may change value | Disabled users remain visible unless filtered |
| `users.table` | lastOperation | Last operation | activity | `lastOperation` | Safe operation summary without secrets | Sort when timestamp exists | Opens details when selected | Em dash for no operation |
| `users.table` | updatedAt | Updated | clock | `updatedAt` | Relative time with title absolute time | Sort | no direct action | Hidden if backend omits field |
| `users.table` | actions | Actions | ellipsis | row command capability map | DropdownMenu trigger | no sort/filter | Opens row actions | Disabled with stale-row reason |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `users.rowActionsMenu` | Row ellipsis | Actions | Copy user ID, View user details, Enable/Disable user, Make/Remove administrator, Reset password, Delete user | First enabled menu item | Escape closes and returns focus to ellipsis | Row command dispatch |
| `users.createDialog` | New user | Create user | Username, Initial password, Confirm password, Enabled, Administrator, Cancel, Create user | Username | Cancel/Escape clears password fields and closes | `POST /api/semantic-shell/users` |
| `users.resetPasswordDialog` | Reset password row action | Reset password | New password, Confirm password, Cancel, Reset password | New password | Cancel/Escape clears password fields and closes | `POST /api/semantic-shell/users/{id}/password` |
| `users.deleteDialog` | Delete user row action | Delete user | Warning summary, Cancel, Delete user | Cancel | Cancel/Escape closes without mutation | `DELETE /api/semantic-shell/users/{id}` |
| `users.forbiddenState` | Unauthorized open attempt | User management requires administrator access | Close | Close | Closes and restores focus | permission guard |

### State ownership

| State | Owner |
|---|---|
| Current principal and permissions | SemanticShell auth/session backend and shell store. |
| Overlay open/close and modal stack | SemanticShell OverlayHost. |
| Active tab | User Management surface local state synchronized to shell overlay state when required. |
| Users data, mutations, audit-safe status | SemanticShell user-management service and frontend query cache. |
| Password draft values | Dialog-local state only; cleared on close, success, error-boundary unmount, and surface unmount. |
| Product access tabs | Shell user-management tab registry; product owns only its contributed tab content and product API adapter. |

### Command/API map

| UI command | Backend/API | Success behavior | Failure behavior |
|---|---|---|---|
| `shell.userManagement.open` | permission check and tab registry read | Overlay opens with Users tab selected | Forbidden state or hidden TopBar icon |
| `users.list` | `GET /api/semantic-shell/users` | DataTable refreshes and status timestamp updates | Cached rows remain with table error banner |
| `users.create` | `POST /api/semantic-shell/users` | Dialog closes, table refreshes, audit-safe success shown | Field/table error; password drafts clear according to close policy |
| `users.update` | `PATCH /api/semantic-shell/users/{id}` | Row updates after backend success | Row error with rollback if optimistic state was used |
| `users.resetPassword` | `POST /api/semantic-shell/users/{id}/password` | Dialog closes, operation summary updates | Dialog error; password drafts remain only until user closes or retries |
| `users.delete` | `DELETE /api/semantic-shell/users/{id}` | Row removed, selection cleared | Confirmation remains with safe error summary |

### Validation and security

| Concern | Required behavior |
|---|---|
| Authorization | `shell.users.manage` required for every frontend affordance and backend endpoint. |
| Admin safety | Backend prevents removing/disabling/deleting the last administrator and prevents deleting current user unless an explicit backend policy permits it. |
| Password handling | Passwords are write-only from UI to backend; never re-rendered, logged, stored in table rows, or shown in operation summaries. |
| Product boundaries | LeumitDB cannot implement base user CRUD; product tabs receive only scoped principal/access data from shell-approved contracts. |
| Audit | Create/update/enable/disable/admin/reset/delete produce safe audit events with actor, target id, action, outcome, and timestamp. |
| Errors | Errors map to field, dialog, row, table, or forbidden state with no secret leakage. |

### Accessibility

| Requirement | Required behavior |
|---|---|
| TopBar icon | Accessible name `Manage users`; hidden for non-admins; focus order remains stable. |
| Overlay | Dialog semantics, labelled title/description, focus trap, Escape handling, focus return to trigger. |
| Tabs | Proper tablist/tab/tabpanel roles and keyboard navigation. |
| DataTable | Header associations, row selection labels, row action labels include target username when practical. |
| DropdownMenu | Arrow navigation, Escape close, typeahead where available, focus return to trigger. |
| Dialogs | Destructive confirmations use alert-dialog semantics; validation summaries use `role="alert"`. |

### Design tokens and styling

| Primitive | Required use |
|---|---|
| Modal shell | Reuse OverlayHost/Dialog tokens from Settings; no product CSS override. |
| Tabs | Use shell shadcn Tabs wrapper. |
| DataTable | Use shell shadcn/TanStack DataTable wrapper; row density follows shell density setting. |
| DropdownMenu | Use shell shadcn DropdownMenu wrapper for row actions. |
| Buttons | Use shell Button variants: primary for New user, destructive for Delete, secondary/ghost for utility actions. |
| Status badges | Use semantic status tokens for Enabled/Disabled/Admin. |

### Generated files and dependency links

| Generated file or dependency | Required link |
|---|---|
| Architecture | [[ApplicationShell/SemanticShell/03-architecture/user-management-model]] |
| Contract | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] |
| TopBar component spec | [[ApplicationShell/SemanticShell/05-frontend/components/top-bar]] |
| OverlayHost component spec | [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] |
| shadcn DataTable resource | [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table]] |
| shadcn DropdownMenu resource | [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu]] |
| LeumitDB bridge | [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] |

### Acceptance criteria

- [ ] Admin-only TopBar user/users icon opens User Management through OverlayHost.
- [ ] User Management is not a LeumitDB contribution, not a Settings tab, not an ActivityBar activity, and not an ExplorerPane node.
- [ ] Users tab uses shell shadcn/TanStack DataTable with declared columns, filters, sorting, selection, and row actions.
- [ ] Row actions use DropdownMenu/context actions; no inline password or admin mutation form is embedded in table cells.
- [ ] Create, reset password, and delete flows use the same OverlayHost modal infrastructure as Settings.
- [ ] Backend user-management contract exists and enforces authorization, password write-only behavior, last-admin safety, and audit events.
- [ ] Product-specific access tabs can be contributed after the built-in Users tab without replacing it or breaking it on product-tab failure.

### Verification steps

1. Inspect specs and confirm no LeumitDB activity, Management tree, or Settings tab owns base User Management.
2. Render an admin TopBar and verify the `Manage users` icon appears on the far right; render non-admin and verify it is absent.
3. Open the surface and verify focus trap, Close behavior, Escape behavior, and focus return use OverlayHost.
4. Verify Users DataTable column labels, context actions, empty/loading/error states, selection count, search, filters, and column menu.
5. Exercise create, update, reset password, and delete against the contract with success and declared failure responses.
6. Register a sample product access tab and verify it appears after Users and cannot hide or replace Users.

## Shell placement

```text
TopBar far right utility cluster
  [Manage users icon]        visible only for admin / shell.users.manage
    -> OverlayHost
      -> UserManagementSurface
        -> Tabs
          Users              shell-owned, built-in
          Product access     future contributed tabs
```

| Shell concern | Required behavior |
|---|---|
| Route | No route required in v1. A future route may deep-link the active tab only if OverlayHost remains owner. |
| ActivityBar | N/A. User Management is not an activity. |
| TopBar | Admin-only right-side user icon opens User Management. |
| ExplorerPane | N/A. No user-management tree node. |
| EditorArea | N/A. Surface is overlay/modal infrastructure. |
| SecondarySideBar | N/A outside overlay. Row details use surface side panel/drawer region or tab detail region inside UserManagementSurface. |
| Panel | N/A by default. User operation summaries appear inside the surface; products may additionally route safe audit summaries to Panel only if specified. |
| OverlayHost | Owns open/close, focus trap, focus return, nested create/reset/delete dialogs, and backdrop behavior. |

## Visual target

Professional administrative data-table workflow, similar in density and action model to shadcn Data Table examples:

- selectable rows;
- sortable columns;
- filter/search input;
- column visibility optional;
- row context actions behind an ellipsis/menu trigger;
- pagination or bounded row count when needed;
- compact action dialogs, not inline forms stuffed into table cells.

## Wireframe — Users tab

```text
TopBar right:                          [user/admin icon]

OverlayHost scrim
┌────────────────────────────────────────────────────────────────────────────┐
│ User management                                                [Close]     │
│ Manage shell users, administrators, and contributed access policy tabs.     │
├────────────────────────────────────────────────────────────────────────────┤
│ [Users] [Access matrices] [Audit]                                          │
├────────────────────────────────────────────────────────────────────────────┤
│ [Search users____________________] [Status ▾] [Role ▾] [Columns ▾] [New]  │
│                                                                            │
│ ┌────────────────────────────────────────────────────────────────────────┐ │
│ │ □  Username       Admin  Status   Last operation        Created/Updated │ │
│ │ □  admin          Yes    Enabled  Password reset OK     2026-05-21     │ │
│ │ □  analyst        No     Enabled  Created by admin      2026-05-20  …  │ │
│ │ □  disabled.user  No     Disabled Disabled by admin     2026-05-19  …  │ │
│ └────────────────────────────────────────────────────────────────────────┘ │
│ 0 of 3 row(s) selected.                         [Previous] [Next]         │
├────────────────────────────────────────────────────────────────────────────┤
│ Last refresh 21:52. User operation errors stay visible here.              │
└────────────────────────────────────────────────────────────────────────────┘

Row actions menu from ellipsis:
  Actions
  ├ Copy user ID
  ├ View user details
  ├ Enable/Disable user
  ├ Make/Remove administrator
  ├ Reset password
  └ Delete user      destructive
```

## Wireframe — future product access matrix tab

```text
┌ User management ───────────────────────────────────────────────────────────┐
│ [Users] [LeumitDB access matrix] [Audit]                                  │
├────────────────────────────────────────────────────────────────────────────┤
│ LeumitDB access matrix                                                     │
│ Product-specific permissions contributed by LeumitDB, rendered by shell.   │
│                                                                            │
│ [Search principals________] [Capability group ▾] [Save changes]           │
│                                                                            │
│ User             Metadata import   VDB publish   Runtime admin             │
│ admin            ✓                 ✓             ✓                         │
│ analyst          ✓                 —             —                         │
│                                                                            │
│ Validation summary / dirty state / product error region                    │
└────────────────────────────────────────────────────────────────────────────┘
```

The access matrix example is a future tab contribution slot. It is not part of the built-in Users tab unless a product contributes a concrete tab spec.

## Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command/API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `topbar.userManagement.open` | Manage users | icon button | user/users | TopBar far right utility cluster | Opens UserManagementSurface. | current principal has `shell.users.manage`. | Hidden for non-admin; disabled only during shell bootstrap. | `shell.userManagement.open` | Enter/Space opens. | `aria-label="Manage users"`; `data-testid="topbar.userManagement.open"` |
| `shell.userManagement.close` | Close | button | close | Surface header | Closes surface and returns focus to TopBar icon. | surface open and no blocking nested operation. | Disabled only when close policy blocks. | `shell.userManagement.close` | Enter/Space; Escape if no dirty/blocking state. | `aria-label="Close user management"` |
| `shell.userManagement.tabs` | User management tabs | Tabs | N/A | Surface below header | Switches built-in and contributed tabs. | at least one visible tab. | disabled tab shows reason. | local tab selection | Arrow keys, Home/End, Enter/Space. | `data-testid="shell.userManagement.tabs"` |
| `users.search` | Search users | input | search | Users toolbar | Filters username/id locally or server-side according to table mode. | Users tab loaded. | disabled during initial load. | local or `shell.users.list` query | Typing filters; Escape clears when focused. | label `Search users`; `data-testid="users.search"` |
| `users.statusFilter` | Status | select/dropdown | filter | Users toolbar | Filters enabled/disabled/all. | Users tab loaded. | disabled during initial load. | local or `shell.users.list` query | Standard select/menu keyboard. | label `Status`; `data-testid="users.statusFilter"` |
| `users.roleFilter` | Role | select/dropdown | shield/user | Users toolbar | Filters admin/user/all. | Users tab loaded. | disabled during initial load. | local or `shell.users.list` query | Standard select/menu keyboard. | label `Role`; `data-testid="users.roleFilter"` |
| `users.columns` | Columns | dropdown menu | columns | Users toolbar | Toggles optional DataTable columns. | Users table has optional columns. | hidden if no optional columns. | local table state | Dropdown keyboard. | `data-testid="users.columns"` |
| `users.newUser` | New user | primary button | plus/user | Users toolbar | Opens create-user dialog. | admin permission and backend available. | disabled with reason when backend unavailable. | `shell.users.create.dialog.open` | Enter/Space. | role button `New user`; `data-testid="users.newUser"` |
| `users.table` | Users | DataTable | N/A | Users tab body | Sort/filter/select/paginate rows; row activation selects detail. | rows loaded. | empty state when no users. | `shell.users.list`, row selection local. | Table keyboard and row action shortcuts. | role grid/table name `Users`; `data-testid="users.table"` |
| `users.row.actions` | Open user actions | icon/menu button | ellipsis | Rightmost row cell | Opens dropdown/context menu for row. | row actions exist. | disabled when row stale/deleted. | local menu open | Enter/Space opens; arrows navigate menu. | `aria-label="Open actions for {username}"`; `data-testid="users.row.actions"` |

## Data table columns

| Column ID | Header | Source field | Required | Sort | Filter | Cell rendering | Notes |
|---|---|---|---:|---|---|---|---|
| `select` | checkbox | row selection | yes | no | no | checkbox | supports bulk future actions only when specified. |
| `username` | Username | `username`, `id` | yes | yes | text search | primary text with optional id subtext | Never wraps into chaotic multi-line row; id truncates with tooltip/copy action. |
| `admin` | Admin | `admin` | yes | yes | role filter | badge/check text `Yes`/`No` | No ambiguous roles array. |
| `enabled` | Status | `enabled` | yes | yes | status filter | status badge Enabled/Disabled | Uses semantic status tokens. |
| `lastOperation` | Last operation | `lastOperation` | recommended | yes | no | compact safe message/status | No secrets. |
| `updatedAt` | Updated | backend metadata when available | optional | yes | no | relative/absolute time | Hide if backend does not provide it. |
| `actions` | N/A | row commands | yes | no | no | ellipsis dropdown trigger | Required; no inline password form in cell. |

## Row action menu

Uses shell DropdownMenu wrapper backed by shadcn/Radix pattern.

| Action ID | Label | Type | Enabled when | Result |
|---|---|---|---|---|
| `users.copyId` | Copy user ID | menu item | row loaded | copies id and shows safe status. |
| `users.viewDetails` | View user details | menu item | row loaded | opens row detail region inside surface. |
| `users.enable` | Enable user | menu item | user disabled | PATCH enabled true. |
| `users.disable` | Disable user | menu item | user enabled and backend allows | PATCH enabled false. |
| `users.makeAdmin` | Make administrator | menu item | user not admin | PATCH admin true. |
| `users.removeAdmin` | Remove administrator | menu item | user admin and not last admin | PATCH admin false. |
| `users.resetPassword` | Reset password | menu item | row loaded | opens reset-password dialog. |
| `users.delete` | Delete user | destructive menu item | not current user and backend allows | opens delete confirmation. |

## Dialogs and modal infrastructure

All dialogs use OverlayHost stack and shell Dialog/AlertDialog primitives. They share the same modal infrastructure requirements as Settings.

| Overlay ID | Trigger | Title | Fields/actions | Default focus | Close behavior | API |
|---|---|---|---|---|---|---|
| `users.createDialog` | New user | Create user | Username, Initial password, Confirm password, Enabled, Administrator, Cancel, Create user | Username | Escape/cancel closes and clears passwords | `POST /api/semantic-shell/users` |
| `users.resetPasswordDialog` | Row action Reset password | Reset password | New password, Confirm password, Cancel, Reset password | New password | Escape/cancel closes and clears passwords | `POST /api/semantic-shell/users/{id}/password` |
| `users.deleteDialog` | Row action Delete user | Delete user | Warning summary, Cancel, Delete user | Cancel | Escape/cancel closes without mutation | `DELETE /api/semantic-shell/users/{id}` |
| `users.forbidden` | forced open by non-admin | User management requires administrator access | Close | Close | closes and restores focus | N/A display state |

Closed nested dialogs must render no pointer-blocking overlay.

## Behavior details

- Opening User Management loads tab descriptors and Users table data.
- If the principal loses admin access while the surface is open, the surface closes or shows forbidden state and clears sensitive draft state.
- Refresh keeps cached rows visible with a stale/refreshing indicator.
- Create/reset password dialogs clear password fields on close, success, and error boundary unmount.
- Row actions update only after backend success; optimistic mutation is allowed only with rollback and audit evidence.
- Delete clears row selection and closes any row detail region after success.
- Product-contributed tabs fail independently; built-in Users tab remains usable if a product tab fails.

## Accessibility

- TopBar icon has label `Manage users` and is not present for non-admins.
- Surface title is `User management`.
- DataTable row action trigger labels include username.
- DropdownMenu supports arrow navigation, Enter/Space activation, Escape close, focus return to trigger.
- Dialogs have labelled titles and descriptions; destructive dialogs use alert-dialog semantics.
- Password fields do not announce or expose previous values.
- Validation summaries use `role="alert"` after submit/validation failure.
- Closing the surface restores focus to `topbar.userManagement.open`.

## Acceptance criteria

- [ ] User Management is opened from an admin-only TopBar user icon.
- [ ] User Management is not implemented as a LeumitDB contribution, Settings tab, activity, or ExplorerPane node.
- [ ] Users tab uses shell DataTable behavior with sorting/filtering/selection/pagination where declared.
- [ ] Row actions use context/dropdown actions, not an inline table-cell form.
- [ ] Create/reset/delete dialogs use the same OverlayHost modal infrastructure as Settings.
- [ ] Non-admin cannot see the TopBar affordance and forced access renders forbidden state.
- [ ] Backend errors map to field, row, table, or dialog errors without losing cached rows unnecessarily.
- [ ] Future product-specific access matrix tabs can be contributed declaratively and fail independently.
- [ ] Browser hit-test verifies closed nested dialogs do not block shell interaction.

## Verification steps

1. Render admin TopBar and verify `Manage users` icon appears at the far right; render non-admin and verify it is hidden.
2. Open User Management and verify focus enters surface; close and verify focus returns.
3. Verify Users DataTable columns, sort/filter/search/selection, row action menu, and pagination/empty/loading/error states.
4. Run create/reset/delete/update with mocked backend success and each declared error code.
5. Register one product access-matrix tab and verify it appears after Users and does not replace base Users tab.
6. Browser test: mount surface with create/reset/delete dialogs closed and prove ActivityBar/TopBar/Explorer/Editor/Panel are clickable after surface close.

## Source references

- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu]]

## Required generated files manifest — 2026-05-20

| Required implementation file | Owner | Depends on | Changes when |
|---|---|---|---|
| `shell/frontend/components/user-management/ShellUserManagementSurface.tsx` | SemanticShell | [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] | User Management surface layout, tab model, or modal stack changes. |
| `shell/frontend/components/user-management/UsersDataTable.tsx` | SemanticShell | [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table]], [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] | Users table columns, row actions, or query contract changes. |
| `shell/frontend/components/user-management/UserRowActionsMenu.tsx` | SemanticShell | [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu]] | Row action set or destructive action policy changes. |
| `shell/frontend/components/user-management/UserDialogs.tsx` | SemanticShell | [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]], [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] | Create/reset/delete dialog fields or validation changes. |
| `shell/backend/user-management/*` | SemanticShell | [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] | User CRUD, password, authorization, or audit contract changes. |
