---
id: shell-user-management-contract-pack
status: draft
kind: contract
owner: SemanticShell
contractKind:
  - schema
  - api
  - command
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/user-management-model.md
  - ApplicationShell/SemanticShell/05-frontend/user-management-surface.md
testingDeps:
  - shell user-management contract tests implemented
  - generated or handwritten adapters declared by manifest
---

# Shell User Management Contract Pack

## Purpose

Define the executable contract pack for first-class SemanticShell user management: principal view, admin user CRUD, password reset, user-management tab descriptors, safe operation summaries, OpenAPI routes, command ids, examples, tests, and generated target declarations.

Base user-management UI and backend semantics are SemanticShell-owned. Product hosts may provide persistence/session adapters, but they do not own the built-in Users tab or base user CRUD behavior.

## Requirements trace

Normative requirements and acceptance criteria are listed in [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/requirements.md]].

## Artifacts

- `api/openapi.yaml`
- `commands/command-registry.yaml`
- `schemas/*.schema.json`
- `examples/valid/*.json`
- `examples/invalid/*.json`
- `tests/contract-test-notes.md`
- `codegen/targets.yaml`

## Contract rules

- Required permission for admin operations is `shell.users.manage`.
- `GET /api/semantic-shell/users/me` is authenticated and returns current principal data used by TopBar.
- User list, create, update, reset password, delete, and tab-list endpoints require `shell.users.manage`.
- Password values are request-only; responses, operation summaries, audit entries, panel output, and screenshots never include passwords or password hashes.
- Last administrator removal is rejected.
- Current-user self-delete is rejected unless a successor account-deletion spec allows it.
- Product access matrix tabs are separate tab contracts and cannot replace or hide the built-in Users tab.
- Product tab failure does not break the built-in Users tab.

## Command/API map

| Action | Path or command id | Request | Response | Required permission |
|---|---|---|---|---|
| Current principal | `GET /api/semantic-shell/users/me` | none | `ShellCurrentPrincipalView` | authenticated |
| List users | `GET /api/semantic-shell/users` | query filter/sort/page | `ShellUserListResponse` | `shell.users.manage` |
| Create user | `POST /api/semantic-shell/users` | `ShellCreateUserRequest` | `ShellUserView` | `shell.users.manage` |
| Update user | `PATCH /api/semantic-shell/users/{userId}` | `ShellUpdateUserRequest` | `ShellUserView` | `shell.users.manage` |
| Reset password | `POST /api/semantic-shell/users/{userId}/password` | `ShellResetPasswordRequest` | `ShellUserOperationSummary` | `shell.users.manage` |
| Delete user | `DELETE /api/semantic-shell/users/{userId}` | none | `ShellUserOperationSummary` | `shell.users.manage` |
| List tabs | `GET /api/semantic-shell/users/tabs` | none | `ShellUserManagementTabDescriptorList` | `shell.users.manage` |

## State and ownership

| State item | Owner | Update path | Reset/invalidated by |
|---|---|---|---|
| Current principal | SemanticShell session/current-principal service | login/session bridge or `/users/me` refresh | logout, session expiry, disabled principal |
| User records | SemanticShell user-management service and host persistence adapter | create/update/reset/delete endpoints | backend mutation success or refresh |
| Password drafts | Dialog-local frontend state | user input only | dialog close, success, surface unmount |
| User-management tabs | Shell tab registry plus product tab providers | tab registry endpoint | registry change or permission change |
| Audit-safe operation summary | Shell audit/service layer | mutating endpoints | new operation or refresh |

## Generated target manifest

| Manifest id | Target path | Source manifest | Edit policy | Verification |
|---|---|---|---|---|
| SH-UM-GF-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/user-management/index.ts` | `codegen/targets.yaml` | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/user-management/api.ts` | `codegen/targets.yaml` | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/semanticshell/usermanagement/ShellUserView.java` | `codegen/targets.yaml` | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/semanticshell/usermanagement/ShellCreateUserRequest.java` | `codegen/targets.yaml` | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/semanticshell/usermanagement/ShellUpdateUserRequest.java` | `codegen/targets.yaml` | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |
| SH-UM-GF-006 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/semanticshell/usermanagement/ShellResetPasswordRequest.java` | `codegen/targets.yaml` | generated-only | `pnpm --dir ApplicationShell/frontend codegen:check` |

Generated target declarations are not evidence that generated files already exist. A successor implementation packet must either commit generated output or declare handwritten adapters outside generated roots.

## Acceptance criteria

- [ ] Contract-pack validators pass for this pack.
- [ ] JSON schemas parse and examples validate according to contract-artifact checks.
- [ ] OpenAPI lists all first-class shell user-management endpoints.
- [ ] Command registry uses shell-owned command ids, not LeumitDB command ids.
- [ ] Non-admin, last-admin, duplicate-name, not-found, self-delete, and validation failures map to declared error codes.
- [ ] Product access-matrix tab failure does not break the built-in Users tab.
