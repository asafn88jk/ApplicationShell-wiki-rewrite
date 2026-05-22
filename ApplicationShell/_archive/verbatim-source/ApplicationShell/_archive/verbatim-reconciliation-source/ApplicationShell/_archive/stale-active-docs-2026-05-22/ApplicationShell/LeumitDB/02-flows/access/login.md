---
id: leumitdb-login-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Login Flow

## E2E Name

`login-enabled-user`

## Seed State

```text
LeumitDB user:
  username: asaf
  password: secret
  enabled: true
  admin: true

LeumitDB user:
  username: disabled
  password: secret
  enabled: false
  admin: false
```

## Happy Path

1. Browser opens `/`.
2. Login screen is visible.
3. User enters `asaf`.
4. User enters `secret`.
5. User clicks `Sign in`.
6. Backend authenticates local LeumitDB user.
7. Frontend opens the shell.
8. Default activity is visible.
9. Current user menu shows `asaf`.

## Expected API Calls

```text
POST /api/leumitdb/login
GET  /api/leumitdb/me
```

Login request body:

```json
{
  "username": "asaf",
  "password": "secret"
}
```

`GET /api/leumitdb/me` response body:

```json
{
  "username": "asaf",
  "enabled": true,
  "admin": true
}
```

## UI Assertions

```text
login form is gone
shell frame is visible
activity rail is visible
current user label is asaf
```

## Rejection Cases

Disabled user:

1. User enters `disabled` / `secret`.
2. User clicks `Sign in`.
3. Login screen remains visible.
4. Error text says `User is disabled`.

Wrong password:

1. User enters `asaf` / `wrong`.
2. User clicks `Sign in`.
3. Login screen remains visible.
4. Error text says `Invalid username or password`.

## Avatica Link

The same LeumitDB username/password is used for Avatica login.

## Purpose

Define the user/system behavior for Login Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- User-visible steps render in the activity layout named by the flow.
- Commands appear through declared toolbar/context/menu placements.
- Blocking progress renders in OperationDialog; durable output renders in Panel when requested.

## Failure behavior

- Required selection or input missing: command disabled or inline validation message.
- Backend rejection: show validation/error result and keep editable state intact.
- Operation failure: terminal OperationDialog failure plus Panel summary when routed.
- Unavailable data: show loading/error/empty state in the owning pane.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- E2E check: happy path and rejection path are both asserted.
- Contract check: requests/results/events match referenced contracts.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-005`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | `/` unauthenticated entry; protected shell is not mounted before session bootstrap succeeds. |
| ActivityBar item | N/A: no ActivityBar item before login; authenticated shell appears after successful session bootstrap. |
| ExplorerPane group/node | N/A before login; session failure keeps the user on the login surface. |
| EditorArea surface id | `leumitdb.login`. |
| SecondarySideBar behavior | Hidden while unauthenticated. |
| Panel behavior | Hidden until authenticated; login errors render inline on the login surface. |
| OverlayHost/dialog/toast behavior | Login does not open modal overlays; password fields clear when a login request settles. |
| Current-user/session prerequisite | `GET /api/leumitdb/me` returns 401 before login and user data after login. |
| Role visibility | All enabled users may attempt login; admin-only controls remain hidden until shell bootstrap. |
| Unauthenticated behavior | Render login screen only. |
| Forbidden behavior | Disabled or rejected user remains on login surface with error alert. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.login.open` | Login Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.login.open` | `data-testid="leumitdb.login.open"; aria-label="Open Login Flow"` |
| `leumitdb.login.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.login.refresh` | `data-testid="leumitdb.login.refresh"` |
| `leumitdb.login.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.login.filter.local` | `data-testid="leumitdb.login.search"` |
| `leumitdb.login.list` | Login Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.login.select` | `data-testid="leumitdb.login.list"; role="tree" or role="table"` |
| `leumitdb.login.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.login.apply` | `data-testid="leumitdb.login.primary"` |
| `leumitdb.login.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.login.select` | `data-testid="leumitdb.login.details"` |
| `leumitdb.login.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.login.cancel` | `data-testid="leumitdb.login.cancel"` |
| `leumitdb.login.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.login.submit` | `data-testid="leumitdb.login.submit"` |
| `leumitdb.login.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.login.error"; role="alert"` |
| `leumitdb.login.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.login.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/access/login.md` plus row `IRT-005` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-005`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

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
| GF-IRT-005-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
