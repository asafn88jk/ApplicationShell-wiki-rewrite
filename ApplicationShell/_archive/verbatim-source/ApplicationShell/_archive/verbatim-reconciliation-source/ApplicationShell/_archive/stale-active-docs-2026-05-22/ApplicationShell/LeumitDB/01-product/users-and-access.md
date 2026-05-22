---
id: leumitdb-users-and-access
status: draft
kind: product
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope.md
  - ApplicationShell/LeumitDB/04-contracts/users/spec.md
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md
testingDeps: []
---

# Users And Access

LeumitDB has local username/password users.

The same LeumitDB username/password gates:

- management and authoring frontend access;
- Avatica JDBC access.

LeumitDB users are application users. They are not IBM i users.

IBM i username/password values live inside per-user IBM i connection profiles managed in LeumitDB.

## User model

Each user has:

```text
id
username
passwordHash
enabled
admin
displayName optional
```

Rules:

- `id` is the stable internal UUID used for ownership.
- `username` is the login name.
- Passwords are stored only as Spring Security BCrypt encoded hashes with strength `12`.
- Stored password hashes use the `{bcrypt}` prefix for new hashes; legacy BCrypt strings without a prefix may be verified and rewritten with `{bcrypt}` after successful login or password reset.
- Disabled users cannot use frontend or Avatica.
- Admin users manage users and can override object access rules except secret reads.
- Self-registration is not implemented.

## Login session and bootstrap admin

Frontend login uses only the local LeumitDB username/password form. Successful login creates a server-side Spring Security HTTP session and sends an `HttpOnly` `leumitdb_session` cookie. The cookie is `SameSite=Lax`; it is `Secure` whenever HTTPS is used. Login rotates the session id, logout invalidates the session, and disabling a user rejects new sessions and invalidates that user's existing frontend sessions.

Avatica does not use the browser session. Avatica clients send LeumitDB username/password through Calcite Avatica BASIC credentials (`avatica_user` and `avatica_password`) and are checked against the same local user table and enabled flag.

Bootstrap admin seeding is allowed only when the user table is empty. Startup reads `LEUMITDB_BOOTSTRAP_ADMIN_USERNAME` and `LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD`, creates one enabled `admin=true` user, stores a BCrypt hash, and logs only the username. If the table already has any user, bootstrap variables are ignored. If the table is empty and either variable is missing or blank, startup fails closed rather than creating a default password.

## Credential Separation

LeumitDB credentials:

```text
username
password
```

Used for:

```text
frontend login
Avatica JDBC login
```

IBM i profile credentials:

```text
IBM i username
IBM i password
```

Used for:

```text
backend runtime connection to IBM i
metadata import and refresh
Avatica query execution after profile selection
```

IBM i credentials are not entered in the Avatica URL. URL examples should prefer separate JDBC properties for LeumitDB credentials; all-in-one URLs with `avatica_password` are allowed only as scrubbed local fixtures.

## Per-User Connection Profiles

Connection profiles are per LeumitDB user.

Two users may both have a profile named `PROD`. Profile lookup always uses the authenticated LeumitDB user's `id` plus profile name or profile UUID; profile name alone is never global. Admin users can manage profile records through admin flows but cannot decrypt or read saved IBM i passwords.

When `asaf` connects to:

```text
/avatica/claims/PROD
```

backend uses profile `PROD` owned by `asaf`.

When `mira` connects to the same path with Mira's LeumitDB password, backend uses profile `PROD` owned by `mira`.

If that profile does not exist for the authenticated user, the connection is rejected.

## Object ownership and visibility

Ownable authored objects use:

```text
ownerUserId
visibility: private | public
```

Current ownable objects:

```text
MetadataSet / L0 Catalog
VirtualDb
```

Connection profiles are owner-only and do not have public visibility.

Compiled/running VDB runtime objects inherit access from the parent VDB and version. They do not carry separate ownership.

## Public and private meaning

Public VDB means:

```text
listed for authenticated users
viewable read-only by non-owners
usable through Avatica by authenticated users
clonable by authenticated users
editable only by owner/admin
```

Private VDB means:

```text
owner/admin only for list, view, use, clone, edit, delete, publish
```

Published L0 catalogs expose metadata facts, not data rows or credentials.

Draft metadata sets, draft L0 versions, and draft VDB content are owner/admin only.

## Global Metadata Pool

Imported metadata facts are backend facts shared by the system.

They are not directly browsed as user-owned objects.

Named metadata sets and L0 catalogs control:

```text
visible organization
membership
version selection
who can edit the grouping
```

A private metadata set hides its name, membership, drafts, and authoring notes from other users. It does not grant exclusive ownership over the underlying imported facts.

If the same IBM i object appears in another user's public set, that public set may expose the metadata facts it includes.

## Active Runtime Connection

Active runtime connection is stored in the server-side frontend HTTP session for the logged-in LeumitDB user.

Only one browser window per user is assumed.

The session stores only the active profile UUID, profile name, user UUID, and timestamps. It never stores IBM i passwords, encrypted IBM i password values, JDBC properties, or open JDBC connections.

The active runtime connection is used by Metadata Catalog import and refresh.

It is not used to decide Avatica query profile. Avatica query profile comes from the JDBC URL/profile selector and is resolved for the authenticated user.

## Curated resource

- [[ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope]]

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-004`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-06 — Validation model and SHACL applicability | satisfied | See `IR-06` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-06 validation model and SHACL applicability

| Validation layer | Applicability and evidence requirement |
|---|---|
| Client-side validation | applies for forms and filters; required fields and local consistency checks block submit. |
| Backend DTO/schema validation | applies for every REST/command payload before service execution. |
| Product-rule validation | applies for permissions, ownership, lifecycle, and state-transition rules. |
| Security/permission validation | applies for session identity and admin/owner visibility rules. |
| Persistence/database constraints | applies when saved records are created, updated, or deleted. |
| SHACL/Jena validation | N/A: no SHACL because this slice is not semantic graph or VDB validation. |
| Contract-pack validation | applies when this note consumes JSON schema, OpenAPI, command YAML, target-file declarations, or examples. |
| Generated-client validation | applies when generated DTO/API clients are used; otherwise N/A with handwritten adapter review. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-004-001: Users And Access has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-004-002: Missing items `IR-06, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-004-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-004-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/01-product/users-and-access.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/01-product/users-and-access.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/01-product/users-and-access.md` plus row `IRT-004` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-004`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/users` | [[ApplicationShell/LeumitDB/04-contracts/users]]; source spec [[ApplicationShell/LeumitDB/04-contracts/users/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/ibmi-connection-profiles` | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/users/requirements]] | requirements input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/schemas/CreateUserRequest.schema.json]] | schema input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/schemas/ErrorResponse.schema.json]] | schema input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/schemas/LoginRequest.schema.json]] | schema input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/schemas/LoginResponse.schema.json]] | schema input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/schemas/UpdateUserRequest.schema.json]] | schema input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/schemas/UserView.schema.json]] | schema input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/api/openapi.yaml]] | OpenAPI input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/examples/invalid/create-user-missing-password.json]] | fixture/example input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/examples/invalid/user-view-leaks-password-hash.json]] | fixture/example input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/examples/valid/create-user.json]] | fixture/example input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/examples/valid/login-request.json]] | fixture/example input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/examples/valid/me-response.json]] | fixture/example input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/tests/contract-test-notes]] | contract test input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/tests/executable-checks]] | contract test input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/users/tests/gap-closure-tests]] | contract test input for `LeumitDB/users` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` plus 3 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]] | requirements input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ActiveRuntimeConnectionView.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectionProfileView.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/CreateConnectionProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ErrorResponse.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/UpdateConnectionProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml]] | OpenAPI input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/commands/connection-profile.commands.yaml]] | command catalog input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-missing-password.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-with-custom-port.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/view-leaks-password.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/active-runtime-connection.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/connect-profile-request.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/create-prod.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/profile-view.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/update-default-schema.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/contract-test-notes]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/executable-checks]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/gap-closure-tests]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-004-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UserView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-008 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-009 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-010 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-011 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-012 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ErrorResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-013 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/UpdateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-014 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-004-015 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
