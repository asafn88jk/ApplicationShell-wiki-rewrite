---
id: leumitdb-users-contract-pack
status: active
kind: contract
owner: LeumitDB
contractKind:
  - schema
  - api
  - persistence
sourceNote: ApplicationShell/LeumitDB/04-contracts/users.md
implementationDeps: []
testingDeps: []
---

# Users Contract Pack

## Boundary correction — shell-owned user management — 2026-05-21

This LeumitDB users contract pack is retained as host-adapter/legacy contract material. The normative owner for base user-management UI, admin CRUD semantics, permissions, password reset behavior, and future product access-matrix tab extension is [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]. New implementation packets must not implement a LeumitDB-owned base user-management surface from this pack.

## Purpose

Define host-adapter username/password login, current-principal lookup, user flags, persistence, examples, tests, and generated DTO targets used by the SemanticShell user-management contract.

## Artifacts

- `api/`
- `codegen/`
- `examples/`
- `open-gaps.md`
- [requirements.md](requirements.md)
- `persistence/`
- `schemas/`
- `tests/`

## Contract rules

- Frontend and Avatica authenticate host shell users with username/password only.
- Frontend login uses a server-side Spring Security HTTP session and `leumitdb_session` cookie.
- Avatica login uses HTTP Basic credentials supplied as `avatica_user` and `avatica_password`; it does not use the frontend session.
- Each user has a stable internal UUID used for object ownership.
- Password hashes are Spring Security BCrypt hashes with strength `12`; new hashes use the `{bcrypt}` prefix.
- Bootstrap admin seeding runs only when the user table is empty and non-blank bootstrap username/password configuration is present.
- Disabled users cannot use the frontend or Avatica.
- Shell-owned admin endpoints and host adapters reject non-admin users.
- The `admin` flag is the only elevated user flag.
- API responses never include password hashes or password values.

## Checks

- JSON schemas parse and validate the examples in this pack.
- API or command artifacts are checked by the contract-pack validator when present.
- Test notes list implementation and E2E expectations without mocks.
- Open gaps list decisions not fixed by current specs.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `users` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `api`
  - `codegen`
  - `examples`
  - `open-gaps.md`
  - `persistence`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 1 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- User API error codes are `USER_INVALID_LOGIN`, `USER_DISABLED`, `USER_NOT_ADMIN`, `USER_NOT_FOUND`, `USER_DUPLICATE_NAME`, and `USER_VALIDATION_FAILED`.
- Frontend login uses the Spring Security server-side HTTP session and `leumitdb_session` cookie.
- Avatica login uses HTTP Basic username/password and does not use the frontend browser session.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-072`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: users/session contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/users/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/users/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement are carried by [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]; [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] only records the LeumitDB non-ownership boundary. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| host session REST API | login/logout/current-user | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/api.ts` then handwritten API adapter | `POST /api/leumitdb/login`, `POST /api/leumitdb/logout`, `GET /api/leumitdb/me` | `LoginRequest` | `LoginResponse`, `UserView`, `ErrorResponse` | session/current-principal cache updates; password fields cleared | `USER_INVALID_LOGIN`, `USER_DISABLED` |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Current LeumitDB user | backend HTTP session plus frontend server-state cache | `POST /api/leumitdb/login` or `GET /api/leumitdb/me` | login/logout/me endpoints | server session and cookie | logout/session expiry/disabled user | users OpenAPI and UI-management E2E |
| User records | host persistence adapter for shell users | bootstrap seed or shell create user | SemanticShell user-management endpoints | users table | shell update/delete or session expiry | shell user-management contract tests plus host adapter tests |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/index.ts` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/api.ts` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UserView.java` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` | `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/users/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/users` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/users --max-errors 120` |
| Spring Security HTTP session and BCrypt | backend security stack; BCrypt strength `12` | login/logout/current-user endpoints | Session, cookie, or hash policy changes require users OpenAPI, DTO examples, and frontend user-management controls to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/users/examples/valid/create-user.json`.

```json
{
  "username": "mira",
  "password": "secret",
  "enabled": true,
  "admin": false
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-072-001: The generated target paths for `users` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-072-002: Local schemas/API/command manifests and valid/invalid fixtures for `users` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-072-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/users/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/users --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-072`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/users` | [[ApplicationShell/LeumitDB/04-contracts/users]]; source spec [[ApplicationShell/LeumitDB/04-contracts/users/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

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

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-072-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-072-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-072-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-072-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-072-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UserView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-072-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-072-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
