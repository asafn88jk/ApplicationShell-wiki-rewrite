---
id: shell-user-management-model
status: draft
kind: architecture
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/user-management-surface.md
  - ApplicationShell/SemanticShell/04-contracts/user-management-contract.md
  - ApplicationShell/SemanticShell/05-frontend/components/top-bar.md
  - ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md
  - ApplicationShell/SemanticShell/03-architecture/settings-contribution-model.md
testingDeps:
  - SemanticShell backend user-management service implemented
  - TopBar admin affordance implemented
  - OverlayHost stack implemented
  - shell DataTable and DropdownMenu primitives implemented
---

# Shell User Management Model

## Purpose

User Management is a first-class SemanticShell capability with frontend, overlay, command, and backend machinery. It is not a LeumitDB contribution and not a product activity.

SemanticShell owns:

- user-management backend contracts and service interfaces;
- user/principal/session administration semantics;
- admin-only TopBar access affordance;
- tabbed User Management surface;
- user list shadcn/TanStack-style data table;
- row context actions;
- create/reset/delete dialogs through OverlayHost;
- future tab contribution slot for product-specific access matrices.

Products may contribute optional user-management tabs, access-matrix providers, and permission labels. Products do not own the built-in Users tab or base CRUD mechanics.

## Shell placement

```text
TopBar right side
  -> admin-only user icon button
  -> OverlayHost opens shell.userManagement surface
  -> tabbed User Management surface
      Users tab            shell-owned
      Access matrix tabs   future product-contributed tabs
```

User Management does not appear as:

- a LeumitDB activity;
- a LeumitDB ExplorerPane node;
- a Settings tab;
- a product-local modal or product contribution component.

## TopBar access rule

| Principal state | TopBar user-management affordance |
|---|---|
| authenticated admin / has `shell.users.manage` | Show right-side user icon button. |
| authenticated non-admin | Hide user-management icon; may still show normal current-user/session affordance if specified elsewhere. |
| unauthenticated | Hide user-management icon. |
| admin state loading | Hide until principal is known or show disabled skeleton only if shell session UX requires it. |

The button label is `Manage users`. Icon: user/users icon, placed in the far-right TopBar utility cluster.

## Backend machinery

SemanticShell backend owns the base user administration service contract. A product host may provide persistence adapters, but the base API shape and validation semantics are shell contracts.

Required backend components for an implementation packet:

| Component | Responsibility |
|---|---|
| `ShellUserManagementController` | HTTP/API boundary for list/create/update/delete/reset and tab metadata. |
| `ShellUserManagementService` | Product-independent user admin rules: admin check, list, create, update flags, reset password, delete, last-admin protection. |
| `ShellUserRepository` or adapter | Persistence boundary for users/principals. |
| `ShellPasswordService` | Hashing and password policy checks. |
| `ShellCurrentPrincipalService` | Current session/principal and admin permission resolution. |
| `ShellUserManagementAuditService` | Audit trail for user administration actions. |
| `ShellUserManagementTabRegistry` | Registers shell and product-contributed tabs such as access matrices. |
| `ProductAccessMatrixProvider` | Optional product extension point for product-specific user/role/capability matrices. |

No implementation-ready packet may ship frontend User Management without the corresponding backend/controller/service/repository or explicit verified use of existing shell backend machinery.

## Contribution extension point

Future product-specific tabs use a user-management tab contribution model, not the Settings contribution model.

```ts
type ShellUserManagementTabContribution = {
  id: string
  label: string
  owner: 'shell' | 'client' | 'plugin'
  order?: number
  visibleWhen?: PrincipalPredicate
  disabledReason?: string
  kind: 'access-matrix' | 'audit' | 'policy' | 'custom-model'
  model: ShellUserManagementTabModel
  persistence?: ShellUserManagementTabPersistence
  validation?: ShellUserManagementTabValidation
}
```

Rules:

- Built-in tab `shell.userManagement.users` is first and shell-owned.
- Product tabs cannot replace or hide the built-in Users tab.
- Product tabs may show access matrices, entitlement summaries, product-specific role bindings, and policy previews.
- Product tabs must not render raw React/native controls in product code; they provide declarative models rendered by shell hosts.
- Product tabs must not expose secrets or backend-only role internals.

## State ownership

| State | Owner |
|---|---|
| Open/closed surface | OverlayHost stack. |
| Active user-management tab | Shell user-management surface state. |
| User list rows, filters, sort, pagination, row selection | Shell user-management data table state. |
| Base user CRUD saved data | SemanticShell backend user-management service and persistence adapter. |
| Product access matrix values | Product tab provider/backend, rendered by shell host. |
| Create/reset/delete dialog open state | OverlayHost descriptors and shell dialog primitives. |
| Audit trail | Shell user-management audit service. |

## Acceptance criteria

- [ ] User Management has no active LeumitDB contribution ownership.
- [ ] Admin-only TopBar user icon opens User Management through OverlayHost.
- [ ] Built-in Users tab renders through shell DataTable and context action primitives.
- [ ] Base user CRUD is backed by shell backend machinery, not product UI-only state.
- [ ] Product-specific access matrices can be contributed as future tabs without turning User Management into Settings or a product activity.
- [ ] Non-admin users cannot see or activate the user-management affordance.
- [ ] Overlay closed state never blocks shell interaction.
