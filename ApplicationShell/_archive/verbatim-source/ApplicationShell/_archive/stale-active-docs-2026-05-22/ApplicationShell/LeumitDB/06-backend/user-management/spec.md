---
id: leumitdb-user-management
status: active
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/01-product/users-and-access.md
  - ApplicationShell/LeumitDB/01-product/permissions-model.md
  - ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope.md
  - ApplicationShell/LeumitDB/04-contracts/users/api/openapi.yaml
  - ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml
  - ApplicationShell/LeumitDB/04-contracts/object-permissions/spec.md
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql
  - ApplicationShell/LeumitDB/06-backend/backend-root.md
testingDeps:
  - ApplicationShell/backend Maven scaffold exists
  - Spring Security configured
  - user persistence migration installed
  - object visibility persistence installed
---

# User Management

## Boundary correction — SemanticShell ownership — 2026-05-21

This backend note is retained as the LeumitDB host adapter/persistence bridge for shell users, sessions, password hashing, and Avatica identity. Normative base user-management UI/API semantics are owned by [[ApplicationShell/SemanticShell/03-architecture/user-management-model]] and [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]. LeumitDB must not expose a product-owned admin user-management activity, ExplorerPane node, Settings tab, or `/api/leumitdb/users` UI contract as the base implementation basis.

The host application stores shell username/password principals and uses Spring Security for frontend and Avatica authentication through the SemanticShell user-management contract.

No other frontend login mode is implemented in this phase. Username/password is the only login method in scope unless a successor shell auth/session spec replaces it.

## Required contracts

- Users API: [[ApplicationShell/LeumitDB/04-contracts/users/api/openapi.yaml]]
- Generated users DTO target package: `com.applicationshell.generated.leumitdb.users`
- Object permission DTO: [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]]
- Connection profiles API: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml]]

## Spring Security foundation

LeumitDB uses:

```text
React login form
  -> Spring Security form-compatible login endpoint
  -> server-side session cookie `leumitdb_session`
  -> Spring Security Authentication
  -> LeumitPrincipal with user UUID
  -> LeumitAuthorizationService for object actions
```

Packet 002 implements browser session login only. HTTP Basic is deferred to the Avatica packet. When the Avatica packet adds Basic auth for Avatica client login using `avatica_user` and `avatica_password` as local LeumitDB username/password, it must be scoped away from `/api/leumitdb/**`. Browser session endpoints under `/api/leumitdb/**` must not issue Basic challenges.

Method-level guards are enabled for controller/service methods that need object action checks.

Spring Security references checked:

- username/password authentication and form login;
- path-scoped authentication configuration, with HTTP Basic deferred to the Avatica packet;
- custom `UserDetailsService` with DAO authentication;
- `PasswordEncoder`/BCrypt usage;
- `@EnableMethodSecurity` and `@PreAuthorize`.

## User persistence

Table shape:

```sql
create table leumitdb_users (
  id uuid primary key,
  username varchar(128) not null unique,
  password_hash text not null,
  enabled boolean not null,
  admin boolean not null,
  display_name varchar(255),
  created_at timestamp not null,
  updated_at timestamp not null,
  constraint ck_leumitdb_users_username_not_blank check (length(trim(username)) > 0),
  constraint ck_leumitdb_users_password_hash_not_blank check (length(trim(password_hash)) > 0)
);

create unique index ux_leumitdb_users_username_ci
  on leumitdb_users (lower(username));
```

Rules:

- `id` is the stable internal UUID used by `ownerUserId` fields.
- `username` is case-insensitively unique.
- `password_hash` stores an encoded password hash only.
- New password hashes use Spring Security BCrypt strength `12` with a `{bcrypt}` prefix.
- Legacy BCrypt hashes without a prefix may be verified and rewritten to `{bcrypt}` after successful login or password reset; unsupported formats reject login.
- `enabled=false` rejects frontend and Avatica login.
- `admin=true` grants admin endpoints and object-action override except secret read.

## Target implementation files

### Access package

| File | Role |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/LeumitUser.java` | JPA/JDBC entity with `id`, `username`, `passwordHash`, `enabled`, `admin`, optional `displayName`, timestamps. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/LeumitUserRepository.java` | Repository with `findByUsernameIgnoreCase`, `existsByUsernameIgnoreCase`, CRUD. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/LeumitPrincipal.java` | Spring `UserDetails` carrying `userId`, username, password hash, enabled, admin. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/LeumitUserDetailsService.java` | Database-backed `UserDetailsService`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/SecurityConfig.java` | Security filter chain, form-compatible login endpoint, CookieCsrfTokenRepository setup, method security, BCrypt strength `12` password encoder, `leumitdb_session` cookie settings, and no browser Basic challenge for `/api/leumitdb/**`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/CurrentUserResolver.java` | Reads `LeumitPrincipal` from `Authentication`; exposes `requireUserId()` and `isAdmin()`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/ShellUserManagementControllerAdapter.java` | Host adapter for shell-owned admin user-management endpoints; path and DTO semantics follow [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/ShellUserManagementServiceAdapter.java` | Implements shell create/update/delete/reset semantics against host persistence; password reset follows shell contract. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/access/SelfUserController.java` | Current user read endpoint under `/api/leumitdb/me`. |

### Permission package

| File | Role |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/securityz/Visibility.java` | `PRIVATE`, `PUBLIC`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/securityz/LeumitAction.java` | `LIST`, `VIEW`, `USE`, `CLONE`, `EDIT`, `DELETE`, `PUBLISH`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/securityz/ObjectPermissionDto.java` | DTO matching [[ApplicationShell/LeumitDB/04-contracts/object-permissions/schemas/object-permission.schema.json]]. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/securityz/LeumitAuthorizationService.java` | Object action checks for profiles, metadata sets/L0 catalogs, VDBs, and function packs if added. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/securityz/DefaultLeumitAuthorizationService.java` | Implements owner/public/admin matrices from [[ApplicationShell/LeumitDB/01-product/permissions-model]]. |

### Avatica access package

| File | Role |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/AvaticaAccessGuard.java` | Checks `USE` on VDB and resolves selected user-owned IBM i profile before session open. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/RunningVdbSession.java` | Session pin record: user, VDB version, L0 versions, profile UUIDs. |

## Maven dependencies

Add these when `ApplicationShell/backend/pom.xml` is created:

| Dependency | Use |
|---|---|
| `org.springframework.boot:spring-boot-starter-security` | Spring Security web/session/basic/method security. |
| `org.springframework.boot:spring-boot-starter-web` | API controllers and Spring web app. |
| `org.springframework.boot:spring-boot-starter-validation` | Request validation. |
| `org.springframework.boot:spring-boot-starter-data-jpa` or `spring-boot-starter-jdbc` | User/profile/object persistence. Pick one backend persistence approach and keep it consistent. |
| `org.flywaydb:flyway-core` | Database migrations. |
| `com.h2database:h2` with test scope | Fixture-backed tests. |


## Password hashing and bootstrap admin

Password handling rules:

- Use Spring Security BCrypt strength `12` for create, reset, and bootstrap admin passwords.
- Store new hashes with the `{bcrypt}` prefix.
- Verify legacy BCrypt strings without a prefix only long enough to rewrite them to the current format after successful password verification.
- Reject unsupported password hash formats.
- Never log plaintext passwords, password hashes, password reset values, or session ids.

Bootstrap admin rules:

- Bootstrap runs only when the user table is empty.
- Read `LEUMITDB_BOOTSTRAP_ADMIN_USERNAME` and `LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD` from backend secret/runtime configuration.
- Both values must be non-blank; otherwise startup fails closed while the table is empty.
- Create exactly one enabled `admin=true` user with a BCrypt hash and log only the username.
- Once any user exists, bootstrap configuration is ignored and must not update existing users.

## Frontend session rules

- Frontend login creates a server-side Spring Security HTTP session and sends `leumitdb_session`.
- Cookie attributes: `HttpOnly`, `SameSite=Lax`, and `Secure` whenever HTTPS is used.
- Login rotates the session id.
- Logout invalidates the server-side session and clears the cookie.
- Disabling a user invalidates existing frontend sessions for that user or forces those sessions to be rejected on the next request, and rejects new frontend and Avatica logins.
- For an already-authenticated user disabled by an admin, the next `/api/leumitdb/me` call or protected write returns `401` or `403`; the old session must not continue to authorize work.
- React stores current-user server state only; it does not store password values or long-lived bearer credentials.

## Host session API surface

OpenAPI server base for the host adapter: `/api/leumitdb`.

Implemented host session paths:

- `POST /api/leumitdb/login`
- `POST /api/leumitdb/logout`
- `GET /api/leumitdb/me`

Base user administration paths are SemanticShell-owned and are specified by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] under `/api/semantic-shell/users`. Do not add product-owned `/api/leumitdb/users` admin CRUD endpoints as implementation basis.

## Security configuration requirements

- `POST /api/leumitdb/login` accepts username/password.
- Login success returns current user JSON without password hash.
- Login failure returns 401.
- `/api/semantic-shell/users` and nested shell user-management paths require `shell.users.manage`; LeumitDB may provide host adapter services only.
- `/api/leumitdb/me` requires an authenticated enabled user.
- Packet 002 does not implement `/avatica/**` HTTP Basic; the Avatica packet owns that filter chain and VDB `USE` check.
- CSRF handling uses Spring Security `CookieCsrfTokenRepository.withHttpOnlyFalse()` with the Spring Security XSRF cookie name and matching request header name for session-backed browser writes.
- CSRF tests must cover login, logout, and admin user writes with valid and missing/invalid CSRF values.
- `/api/leumitdb/**` browser session endpoints must not issue `WWW-Authenticate: Basic` challenges.
- Password encoder uses Spring Security BCrypt strength `12` and emits `{bcrypt}` hashes.
- The session cookie name is `leumitdb_session`.

## Shell user-management host adapter behavior

- Shell `create user` behavior is owned by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] and may call host persistence through `ShellUserManagementServiceAdapter`.
- Shell `update user` behavior is owned by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] and may change enabled/admin flags through the host adapter.
- Shell `reset password` behavior is owned by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] and stores BCrypt strength `12` hashes through the host adapter.
- Disabling a user invalidates frontend sessions or makes them fail closed on the next request, and rejects new Avatica connections.
- If a logged-in user is disabled by an admin, subsequent `/api/leumitdb/me` or protected write requests from that session return `401` or `403`; the session is invalidated or rejected.
- Shell `delete user` behavior must handle owned profiles and authored objects through explicit cleanup or block rules in the host adapter.
- Regular users can view their own identity at `/api/leumitdb/me`.
- Do not expose product-owned user administration or reset endpoints; use the shell user-management contract.
- API responses never include password hashes or raw passwords.

## Object authorization behavior

`LeumitAuthorizationService` must implement the matrices from [[ApplicationShell/LeumitDB/01-product/permissions-model]].

Minimum methods:

```java
boolean canUseVdb(Authentication auth, UUID vdbId);
boolean canViewVdb(Authentication auth, UUID vdbId);
boolean canEditVdb(Authentication auth, UUID vdbId);
boolean canDeleteVdb(Authentication auth, UUID vdbId);
boolean canPublishVdb(Authentication auth, UUID vdbId);
boolean canCloneVdb(Authentication auth, UUID vdbId);

boolean canUseConnection(Authentication auth, UUID connectionProfileId);
boolean canEditConnection(Authentication auth, UUID connectionProfileId);

ObjectPermissionDto permissionFor(Authentication auth, ObjectRef objectRef);
```

Rules:

- Admin can manage objects but cannot read decrypted IBM i passwords.
- Non-owner public VDB access grants `LIST`, `VIEW`, `USE`, and `CLONE` only.
- Private objects owned by another regular user are not returned by list endpoints.
- Drafts are owner/admin only.

## Avatica behavior

Avatica session opening:

```text
authenticate LeumitDB user
check user enabled
check USE on VDB
resolve profile name/id inside current user's profiles
verify profile owner == current user
open runtime session pinned to user + VDB version + profile UUID
```

Public VDB query by another user uses the querying user's own IBM i profile.

Private VDB query by non-owner regular user is rejected even if the user knows the URL.

## Users API error mapping

Use only the users contract error codes for users/session endpoints.

| Case | HTTP | Error code |
|---|---:|---|
| Invalid login or missing/expired session | 401 | `USER_INVALID_LOGIN` |
| Disabled user login | 401 | `USER_DISABLED` |
| Non-admin on user admin endpoint | 403 | `USER_NOT_ADMIN` |
| Missing user | 404 | `USER_NOT_FOUND` |
| Duplicate username | 409 | `USER_DUPLICATE_NAME` |
| Invalid request body or field value | 400 | `USER_VALIDATION_FAILED` |

Messages must not include passwords, hashes, encrypted IBM i password values, raw session ids, reset values, or bootstrap secrets.

## No-mock checks

- User login succeeds at `/api/leumitdb/login` for enabled user and returns no password hash.
- Disabled user login returns 401 with `USER_DISABLED`.
- Admin can create/list/update/delete users through `/api/semantic-shell/users`; regular user cannot.
- Password reset through `/api/semantic-shell/users/{userId}/password` stores `{bcrypt}` BCrypt strength `12` hash only.
- No product-owned `/api/leumitdb/users`, `/api/admin/users`, or separate product password endpoint is exposed.
- CSRF behavior is covered for login, logout, and admin user writes using `CookieCsrfTokenRepository.withHttpOnlyFalse()` plus the Spring Security XSRF cookie/header pair.
- HTTP Basic is deferred to the Avatica packet; `/api/leumitdb/**` does not require Basic and does not issue browser Basic challenges.
- Bootstrap admin creates exactly one admin only for an empty user table with non-blank bootstrap credentials.
- Frontend login rotates `leumitdb_session`; logout invalidates it; disabled-user sessions stop working.
- An already-authenticated user disabled by an admin gets `401` or `403` on the next `/api/leumitdb/me` or protected write, and the old session no longer authorizes work.
- Two users can both own profile name `prod`; each sees only their own row.
- Public VDB owned by user A appears for user B as read-only and usable.
- User B cannot edit/publish/delete user A's public VDB.
- User B cannot list or query user A's private VDB.
- Avatica query of public VDB by user B resolves user B's IBM i profile.

## Purpose

Define backend behavior for local users, object permission checks, and Avatica access gates.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns users, password hashes, owner ids, visibility, and object versions.
- Server state cache reflects permission-filtered API responses.
- Operation state owns user-visible command progress only.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/users]]
- [[ApplicationShell/LeumitDB/04-contracts/object-permissions]]
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]

## UI behavior

- Backend returns current user and object permission DTOs.
- UI hides or disables command controls from permission DTOs.
- Backend still enforces permission on every command/API/runtime path.

## Failure behavior

- Rejected login creates no session.
- Permission failure writes no saved data.
- Secret values are never returned in errors or operation output.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Backend check: access service rejects non-owner private access.
- Integration/E2E check: user and permission paths run through real Spring app and datasource.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-114`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-01 — Identity and bounded scope | satisfied | See `IR-01` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |
| IR-15 — Evidence chain | satisfied | See `IR-15` subsection below or the explicit packet evidence path. |
| mandatory review | satisfied | Reviewed against IR-SPEC-01 through IR-SPEC-15; unsupported readiness claims are not introduced. |

### IR-SPEC-01 identity and bounded scope

- Frontmatter identity is retained.
- Bounded scope is this note plus the packet task row above.
- In scope: close the listed IR-SPEC gaps for this note.
- Out of scope: product implementation code, broad product readiness claims, and unmanifested edits.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-114-001: User Management has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-114-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-114-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-114-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/06-backend/user-management/spec.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/06-backend/user-management/spec.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/user-management/spec.md` plus row `IRT-114` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

## Required generated files manifest — 2026-05-20

Task row: `IRT-114`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### SemanticShell user-management generated dependency correction

Base user-management CRUD DTOs and API clients are generated from [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml]]. The LeumitDB users contract pack is retained only for login/current-principal host adapter data.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/user-management-contract` | [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml]] | Base user-management CRUD DTOs, API clients, and backend generated declarations. |
| Direct contract dependency `LeumitDB/users` | [[ApplicationShell/LeumitDB/04-contracts/users]]; source spec [[ApplicationShell/LeumitDB/04-contracts/users/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/object-permissions` | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]]; source spec [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/ibmi-connection-profiles` | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/avatica-user-connection` | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/requirements]] | requirements input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/schemas/object-permission.schema.json]] | schema input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/examples/invalid-extra-action.json]] | fixture/example input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/examples/valid-public-vdb-other-user.json]] | fixture/example input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/tests/contract-tests]] | contract test input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/tests/executable-checks]] | contract test input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/tests/gap-closure-tests]] | contract test input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/requirements]] | requirements input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/schemas/AvaticaJdbcConnection.schema.json]] | schema input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml]] | fixture/example input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/executable-checks]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-114-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UserView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-008 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-009 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-010 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-011 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-012 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-013 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-014 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-015 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-016 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ErrorResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-017 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/UpdateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-018 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-019 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-020 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-114-021 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
