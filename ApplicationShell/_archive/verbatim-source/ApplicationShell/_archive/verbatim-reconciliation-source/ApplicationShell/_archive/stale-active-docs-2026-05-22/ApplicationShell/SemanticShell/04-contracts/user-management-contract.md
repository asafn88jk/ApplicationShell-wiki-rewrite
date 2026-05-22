---
id: shell-user-management-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/user-management-model.md
testingDeps:
  - shell backend contract tests implemented
  - frontend adapters generated or handwritten with manifest
---

# Shell User Management Contract

## Purpose

Define the first-class SemanticShell user-management API, DTO, validation, permission, audit, and extension contracts.

This contract supersedes any product-owned `LeumitDB user-admin contribution` as the owner of base user CRUD.

## Principal and permission model

| Concept | Required field/rule |
|---|---|
| Principal id | Stable shell user id. |
| Username | Unique login/display identifier. |
| Enabled | Boolean account-enabled flag. |
| Shell admin | Boolean or permission equivalent granting `shell.users.manage`. |
| Product capabilities | Optional product-contributed access matrix; not part of base shell admin boolean. |

Required permission to open and use User Management: `shell.users.manage`.

## DTOs

```ts
type ShellUserView = {
  id: string
  username: string
  enabled: boolean
  admin: boolean
  lastOperation?: ShellUserOperationSummary
}

type ShellCreateUserRequest = {
  username: string
  password: string
  enabled: boolean
  admin: boolean
}

type ShellUpdateUserRequest = {
  enabled?: boolean
  admin?: boolean
}

type ShellResetPasswordRequest = {
  password: string
}

type ShellUserOperationSummary = {
  operationId: string
  action: string
  status: 'SUCCEEDED' | 'FAILED' | 'RUNNING'
  message: string
  timestamp: string
}

type ShellUserManagementTabDescriptor = {
  id: string
  label: string
  owner: 'shell' | 'client' | 'plugin'
  kind: 'users' | 'access-matrix' | 'audit' | 'policy' | 'custom-model'
  visible: boolean
  disabledReason?: string
}
```

Forbidden in the base DTO unless this contract changes:

- password values in any response;
- password hashes;
- session ids;
- product-specific access matrix fields embedded in `ShellUserView` instead of a contributed tab model;
- ambiguous `roles: string[]` as the base permission model.

## API map

Exact path prefix may be mounted by the host application, but the contract names and payloads are SemanticShell-owned.

| Contract action | Method/path | Permission | Request | Response | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|
| Current principal | `GET /api/semantic-shell/users/me` | authenticated | none | principal view | UI determines admin affordance | 401 unauthenticated; no user-management icon |
| List users | `GET /api/semantic-shell/users` | `shell.users.manage` | query: paging/filter/sort optional | `ShellUserView[]` plus paging metadata when paged | update DataTable rows | inline/table error; previous rows may stay stale |
| Create user | `POST /api/semantic-shell/users` | `shell.users.manage` | `ShellCreateUserRequest` | `ShellUserView` | close dialog, refresh/select row, audit entry | field errors in dialog; no partial create |
| Update user flags | `PATCH /api/semantic-shell/users/{userId}` | `shell.users.manage` | `ShellUpdateUserRequest` | `ShellUserView` | update row, audit entry | row error; row remains unchanged |
| Reset password | `POST /api/semantic-shell/users/{userId}/password` | `shell.users.manage` | `ShellResetPasswordRequest` | operation summary | close dialog, clear password fields, audit entry | dialog field/error; no password retained |
| Delete user | `DELETE /api/semantic-shell/users/{userId}` | `shell.users.manage` | none | operation summary | remove row, clear selection, audit entry | alert dialog/Panel error; row remains |
| List user-management tabs | `GET /api/semantic-shell/users/tabs` | `shell.users.manage` | none | `ShellUserManagementTabDescriptor[]` | render visible tabs | hide unavailable tabs; show shell error if base Users tab missing |
| Product access matrix | product tab contract path | `shell.users.manage` plus product permission if needed | tab-defined | tab-defined | render contributed tab | tab-level error; built-in Users tab unaffected |

## Validation rules

- Username: trimmed, non-empty, unique, within backend policy length.
- Password: non-empty and passes shell password policy; never logged or returned.
- Create requires username, password, enabled, and admin booleans.
- Update flags requires at least one changed flag.
- Last admin removal is rejected.
- Current-user self-delete is rejected unless a future shell account-deletion spec explicitly allows it.
- Delete may be rejected when backend/product ownership rules prevent deletion.
- Product access-matrix tabs validate through their own tab contract and may not weaken base shell admin checks.

## Error codes

| Code | UI location | Message behavior |
|---|---|---|
| `SHELL_USER_NOT_ADMIN` | hidden affordance, forced-open forbidden state, or inline alert | says user management requires administrator access. |
| `SHELL_USER_NOT_FOUND` | DataTable row/Panel | says user no longer exists and suggests refresh. |
| `SHELL_USER_DUPLICATE_USERNAME` | create dialog username field | says username already exists. |
| `SHELL_USER_VALIDATION_FAILED` | dialog fields and summary | maps field errors when available. |
| `SHELL_USER_LAST_ADMIN` | row action disabled/error | says at least one administrator must remain. |
| `SHELL_USER_SELF_DELETE_BLOCKED` | delete dialog/Panel | says current user cannot be deleted. |
| `SHELL_USER_BACKEND_UNAVAILABLE` | table/surface alert | safe availability message; no stack trace. |

## Security and audit

- Every mutating action checks `shell.users.manage` server-side.
- CSRF/session policy follows the host shell backend.
- All mutating actions write audit entries with actor id, target user id, action, status, timestamp, and safe message.
- No audit entry contains passwords, hashes, session ids, or product secrets.
- Product access-matrix tabs may add audit fields only through an approved redaction policy.

## Acceptance criteria

- [ ] Contract tests cover all endpoints/actions listed above.
- [ ] Passwords never appear in responses, logs, audit messages, Panel output, or screenshots.
- [ ] Non-admin requests fail server-side even if the frontend affordance is forced open.
- [ ] Last-admin, self-delete, duplicate-name, not-found, and validation errors map to declared UI locations.
- [ ] Product access-matrix tab failures do not break the built-in Users tab.

## Executable contract-pack binding — 2026-05-21

The executable contract pack for this note lives at [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]]. It contains schemas, OpenAPI, command registry, examples, tests, and generated target declarations.

## Required generated files manifest — 2026-05-21

| Manifest id | Target path | Source manifest | Edit policy | Verification |
|---|---|---|---|---|
| SH-UM-GF-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/user-management/index.ts` | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml]] | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/user-management/api.ts` | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml]] | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/semanticshell/usermanagement/*.java` | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml]] | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-HW-001 | `ApplicationShell/backend/src/main/java/com/leumitdb/access/ShellUserManagementControllerAdapter.java` | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] | handwritten host adapter | backend contract tests and shell user-management service tests |
| SH-UM-HW-002 | `ApplicationShell/backend/src/main/java/com/leumitdb/access/ShellUserManagementServiceAdapter.java` | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] | handwritten host adapter | backend contract tests and shell user-management service tests |

Generated target declarations are not evidence that generated files exist. Implementation packets must either commit generated output or declare handwritten adapters outside generated roots.
