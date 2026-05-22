---
id: leumitdb-users-contract
status: draft
kind: contract
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Users

> [!warning] Ownership boundary\n> Base user management is SemanticShell-owned. This LeumitDB note is retained only for host-adapter, access-profile, or boundary documentation. Do not implement a LeumitDB-owned user-management activity, settings tab, explorer node, or product-local modal from this note.\n\n## Boundary correction — shell-owned user management — 2026-05-21

This LeumitDB users contract pack is retained as host-adapter/legacy contract material. The normative owner for base user-management UI, admin CRUD semantics, permissions, password reset behavior, and future product access-matrix tab extension is [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]. New implementation packets must not implement a LeumitDB-owned base user-management surface from this note.


```ts
type LeumitDbUser = {
  username: string
  passwordHash: string
  enabled: boolean
  admin: boolean
}
```

API responses do not include password hashes.

Allowed user flags:

```text
enabled
admin
```

Rules:

- disabled user cannot use frontend;
- disabled user cannot use Avatica;
- admin user can manage shell users only through SemanticShell User Management;
- non-admin user cannot manage shell users.

## Contract pack

Artifacts live under [[ApplicationShell/LeumitDB/04-contracts/users]].

- Schemas: [[ApplicationShell/LeumitDB/04-contracts/users/schemas/UserView.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/users/schemas/LoginRequest.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/users/schemas/LoginResponse.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/users/schemas/CreateUserRequest.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/users/schemas/UpdateUserRequest.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/users/schemas/ErrorResponse.schema.json]].
- API: [[ApplicationShell/LeumitDB/04-contracts/users/api/openapi.yaml]] covers login/logout/me and admin user CRUD.
- Persistence: [[ApplicationShell/LeumitDB/04-contracts/users/persistence/users.sql]] and [[ApplicationShell/LeumitDB/04-contracts/users/persistence/rules.md]] keep `password_hash` out of API DTOs.
- Examples/tests/codegen: [[ApplicationShell/LeumitDB/04-contracts/users/examples/valid/login-request.json]], [[ApplicationShell/LeumitDB/04-contracts/users/tests/contract-test-notes.md]], [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]].
- Unknowns are tracked in [[ApplicationShell/LeumitDB/04-contracts/users/open-gaps.md]].

## Purpose

Define the boundary model for Users.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Contract data is passed across the declared boundary.
- Long-lived application data stays in backend saved data or server state cache.
- UI-only flags stay in component state or shell store.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid payloads are rejected at the boundary.
- Unknown ids, missing registrations, or unsupported kinds fail startup or command validation.
- Backend failures return typed errors; UI must not infer success from partial data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Contract validation check: required fields, ids, and enum values are enforced.
- Startup check: references to registries, commands, surfaces, and bindings resolve.

## Stale contract/codegen remediation addendum archived — 2026-05-22

The former RPK-003 addendum referenced deleted ApplicationShell implementation/codegen roots. It is no longer active authority. Use the current implementation authority section below.

## Current implementation authority — 2026-05-22

Older generated-file manifests and implementation-ready packet references were archived and are not active authority. This note is retained only for host-adapter/session/persistence context. Current authority is:

- Shell-owned user management: [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]
- Implementation guardrail status: [[ApplicationShell/implementation-guardrail-authority.md]]
- Ownership split: [[ApplicationShell/documentation-merge-map.md]]

Do not implement a LeumitDB-owned user-management activity, settings tab, explorer node, or product-local modal from this pack.
