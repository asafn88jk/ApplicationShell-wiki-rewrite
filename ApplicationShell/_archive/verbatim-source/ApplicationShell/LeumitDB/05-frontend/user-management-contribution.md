---
id: leumitdb-user-management-bridge
status: superseded
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/user-management-model.md
  - ApplicationShell/SemanticShell/05-frontend/user-management-surface.md
  - ApplicationShell/SemanticShell/04-contracts/user-management-contract.md
testingDeps:
  - SemanticShell user-management surface implemented
---

# LeumitDB User Management Bridge

> [!warning] Ownership boundary\n> Base user management is SemanticShell-owned. This LeumitDB note is retained only for host-adapter, access-profile, or boundary documentation. Do not implement a LeumitDB-owned user-management activity, settings tab, explorer node, or product-local modal from this note.\n\n## Binding correction — 2026-05-21

This file path is retained for historical links only. User Management is **not** a LeumitDB contribution.

Normative ownership now lives in:

- [[ApplicationShell/SemanticShell/03-architecture/user-management-model]]
- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]
- [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]

## Current binding decision

```text
SemanticShell owns base user management.
LeumitDB does not register a user-management activity, explorer node, settings tab, or React contribution.
LeumitDB may later contribute product-specific access-matrix tabs to the shell User Management surface.
```

## LeumitDB allowed future contribution

LeumitDB may contribute a tab such as `leumitdb.userManagement.accessMatrix` only through the shell user-management tab extension point.

Allowed examples:

- LeumitDB capability matrix by user: metadata import, VDB publish, runtime administration, function-pack authoring.
- Product-specific entitlement summaries.
- Product-specific audit filters when backed by a shell/user-management tab contract.

Not allowed:

- Replacing the shell Users tab.
- Re-implementing user CRUD in LeumitDB frontend code.
- Registering `management.users` as a LeumitDB activity node.
- Registering User Management as a Settings tab.
- Rendering raw product table/forms for user admin.

## Product tab requirements

Any future LeumitDB access-matrix tab must include:

| Requirement | Required detail |
|---|---|
| Tab id | Stable id, e.g. `leumitdb.userManagement.accessMatrix`. |
| Permission | Requires shell admin plus any LeumitDB-specific authorization. |
| Data contract | Product API/DTO for access matrix rows/columns. |
| UI manifest | Columns, filters, actions, validation, empty/error/loading states. |
| Backend validation | Server-side authorization and product rule enforcement. |
| Audit | Safe audit entries without passwords, IBM i secrets, session ids, or JDBC credentials. |
| Failure isolation | Product tab failure does not break shell Users tab. |

## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component.

### Component identity

| Item | Value |
|---|---|
| Component name | `LeumitDBUserManagementBridge` |
| Component type | support boundary spec |
| Atomic Design level | system integration boundary |
| Owner/status | SemanticShell owns rendered surface; LeumitDB path superseded |
| Consuming component specs | [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] |
| Reason | Prevents LeumitDB from registering base user management as an activity, explorer node, settings tab, or product component. |

### Reachability and shell placement

| Shell concern | Required behavior |
|---|---|
| Route | N/A for LeumitDB. |
| ActivityBar | N/A; no LeumitDB user-management activity. |
| TopBar | SemanticShell admin-only user icon opens User Management. |
| ExplorerPane | N/A; no LeumitDB Users node. |
| EditorArea | N/A. |
| SecondarySideBar | N/A. |
| Panel | N/A. |
| OverlayHost | SemanticShell-owned User Management surface. |

### Wireframe

See [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] for the rendered wireframe. This support spec renders no component.

### Visual anatomy

| Region | Required content |
|---|---|
| LeumitDB activity shell | No user-management visual region. |
| SemanticShell TopBar | Owns admin user-management affordance. |
| SemanticShell OverlayHost | Owns rendered user-management modal. |
| Product access tab slot | LeumitDB may contribute only product-specific access matrix tabs through shell registry. |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | LeumitDB contributes no base user-management control. | N/A | N/A | N/A | N/A | N/A |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | LeumitDB contributes no base user table, tree, or list. | N/A |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | LeumitDB contributes no base user-management overlay, menu, or popover. | N/A |

### State ownership

| State | Owner |
|---|---|
| Base shell users | SemanticShell user-management backend and frontend surface. |
| Password drafts | SemanticShell dialogs only. |
| Admin status | SemanticShell user-management backend. |
| LeumitDB product access matrix | LeumitDB only if contributed through shell user-management tab registry. |

### Command/API map

| UI command | Backend/API | Success behavior | Failure behavior |
|---|---|---|---|
| Base user CRUD | SemanticShell user-management contract | Shell Users tab updates | Shell error handling applies |
| LeumitDB access-matrix save | Product access-matrix API when a concrete tab spec exists | Product tab updates only its matrix | Product tab failure does not break Shell Users tab |

### Validation and security

| Concern | Required behavior |
|---|---|
| Ownership boundary | LeumitDB must not implement base user CRUD, password reset, admin toggles, or user table actions. |
| Permissions | Product access matrix requires shell admin plus product permission. |
| Secrets | Product tabs never receive password values. |
| Failure isolation | Product tab errors cannot blank or disable the shell Users tab. |

### Accessibility

| Requirement | Required behavior |
|---|---|
| Base surface | Accessibility is defined by SemanticShell User Management. |
| Product tab | Any concrete LeumitDB product tab must follow shell Tabs, DataTable, form, and Dialog accessibility requirements. |

### Design tokens and styling

| Primitive | Required use |
|---|---|
| Base surface | SemanticShell tokens only. |
| Product tab | Shell shadcn wrappers and shell tokens only. |
| Product CSS | No product-owned layout CSS for base User Management. |

### Generated files and dependency links

| Generated file or dependency | Required link |
|---|---|
| Shell user-management model | [[ApplicationShell/SemanticShell/03-architecture/user-management-model]] |
| Shell user-management contract | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] |
| Shell user-management surface | [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] |
| LeumitDB Management layout | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]] |

### Acceptance criteria

- [ ] No active LeumitDB implementation imports, exports, registers, or renders a base User Management contribution.
- [ ] LeumitDB Management activity does not include `management.users`.
- [ ] Shell TopBar admin affordance opens first-class SemanticShell User Management.
- [ ] LeumitDB product access matrix appears only as a shell user-management tab contribution with its own concrete spec.

### Verification steps

1. Inspect LeumitDB activity and contribution manifests for absence of base User Management registration.
2. Inspect SemanticShell TopBar/User Management specs for first-class ownership.
3. Verify any LeumitDB access-matrix packet depends on the shell user-management tab registry and not on Settings or Management activity.
4. Run UI component spec validator and confirm this bridge is classified as support spec.
