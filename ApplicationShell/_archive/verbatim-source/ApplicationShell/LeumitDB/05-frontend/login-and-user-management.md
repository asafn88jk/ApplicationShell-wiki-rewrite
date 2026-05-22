---
id: leumitdb-login-and-user-management
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/user-management-model.md
  - ApplicationShell/SemanticShell/04-contracts/user-management-contract.md
  - ApplicationShell/SemanticShell/05-frontend/user-management-surface.md
  - ApplicationShell/LeumitDB/05-frontend/user-management-contribution.md
testingDeps: []
---

# Login And User Management

> [!warning] Ownership boundary\n> Base user management is SemanticShell-owned. This LeumitDB note is retained only for host-adapter, access-profile, or boundary documentation. Do not implement a LeumitDB-owned user-management activity, settings tab, explorer node, or product-local modal from this note.\n\nThis note is retained as a legacy login/user-management pointer. Normative base User Management UI and commands live in [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] and [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]. [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] is a bridge that explicitly forbids LeumitDB ownership of base user management.

Screens:

- shell login/session screen or host login bridge when declared by a shell auth spec;
- current user/session affordance in shell chrome;
- first-class shell User Management surface for admins, opened from TopBar.

Rules:

- base user administration uses SemanticShell user-management contracts;
- admin users manage users only through the shell User Management surface;
- non-admin users cannot see or activate the TopBar user-management affordance;
- password values are never displayed after entry.

## Superseding boundary correction — 2026-05-21

Any section in this historical note that names `leumitdb.login.and.user.management.*`, `userManagement.list`, or a LeumitDB user-management screen is not a basis for new base user-management implementation. Active implementation basis is [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], and [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]].

## Purpose

Define the UI behavior for Login And User Management.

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

Component applicability: support spec / not a rendered component.

Applicability: N/A for direct rendered UI component specification.

### Component identity

| Item | Value |
|---|---|
| Component name | N/A — support specification |
| Component type | `support spec` |
| Atomic Design level | system |
| Owner/status | LeumitDB / follows this note frontmatter |
| Reason | This note is a thin pointer/summary and explicitly states that concrete implementation-level UI and command requirements live in the dedicated user-management contribution. It must not be used alone for implementation. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] for the complete shell user-management surface.
- [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]] for base user-management backend/API behavior.
- [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] for the LeumitDB non-ownership bridge and future product access-matrix tab boundary.
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]] for Management activity placement without a Users node.

### Reachability and shell placement

N/A: this support note has no route, ActivityBar entry, ExplorerPane node, EditorArea surface id, SecondarySideBar behavior, Panel behavior, OverlayHost behavior, session prerequisite, role visibility, unauthenticated behavior, or unauthorized behavior of its own. The consuming rendered component specs listed above own those details.

### Wireframe

N/A: this support note does not render visible UI. Wireframes are required in the consuming rendered component specs.

### Visual anatomy

N/A: this support note does not define visible slots, labels, icons, toolbar groups, validation regions, progress regions, or status regions. Those are owned by consuming rendered component specs.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no behavior-bearing controls. | N/A | N/A | N/A | N/A | N/A |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered table, tree, or list. | N/A |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered overlay, menu, or popover. | N/A |

### State ownership

N/A for direct rendered state. Any local component state, shell store state, server cache state, backend-saved state, operation/progress state, generated DTO state, or third-party runtime state is owned by the consuming rendered component specs and their implementations. This note may name support assumptions only.

### Command/API map

N/A for direct user or lifecycle actions. This support note may reference command ids or contracts, but consuming rendered component specs must map every visible action to a command/API.

### Validation and security

N/A for direct runtime validation. SHACL/Jena applicability is N/A here unless a consuming semantic model component explicitly invokes it. Permission, CSRF/session, error-code mapping, and no-secret logging requirements must be proven in the consuming rendered component specs.

### Accessibility

N/A for direct ARIA, keyboard, focus, contrast, or reduced-motion behavior because no UI is rendered here. Consuming rendered component specs must define accessibility requirements.

### Design tokens and styling

N/A for direct styling because no UI is rendered here. Consuming rendered component specs must use SemanticShell primitives/tokens and define spacing, typography, color, border/radius/elevation, density, focus, error, and responsive behavior.

### Generated files and dependency links

[[ApplicationShell/LeumitDB/05-frontend/login-and-user-management#Required generated files manifest — 2026-05-20]] remains support-only; base users API dependencies are owned by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]].

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Verify implementers cite SemanticShell user-management surface/model/contract before creating or changing base login/user-management UI.

## Current implementation authority — 2026-05-22

Older implementation-ready packet references were archived and are not active authority. This note remains a bridge for login/session context only. Current authority is:

- Shell-owned user management surface: [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]
- Shell-owned user-management contract: [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]
- Implementation guardrail status: [[ApplicationShell/implementation-guardrail-authority.md]]
- Ownership split: [[ApplicationShell/documentation-merge-map.md]]

Do not implement a LeumitDB-owned user-management activity, settings tab, explorer node, or product-local modal from this note.
