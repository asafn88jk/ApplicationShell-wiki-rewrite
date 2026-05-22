---
id: leumitdb-permissions-model
status: draft
kind: product
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope.md
  - ApplicationShell/LeumitDB/04-contracts/users/spec.md
  - ApplicationShell/LeumitDB/06-backend/user-management/spec.md
testingDeps: []
---

# Permissions Model

LeumitDB keeps permissions small.

User flags:

```text
enabled
admin
```

Object fields:

```text
ownerUserId
visibility: private | public
```

Admin override applies to object actions, but not to reading decrypted IBM i passwords.

## Actions

Use exactly these action names:

```text
LIST
VIEW
USE
CLONE
EDIT
DELETE
PUBLISH
```

| Action | Meaning |
|---|---|
| `LIST` | Object appears in explorer/list results. |
| `VIEW` | Object details and read-only content can be opened. |
| `USE` | Object can be consumed or executed, including Avatica query access. |
| `CLONE` | A copy can be created under the current user. |
| `EDIT` | Draft/content/settings can be modified. |
| `DELETE` | Object can be removed. |
| `PUBLISH` | Draft can become a visible/active version. |

## Global command access

| Command area | Enabled user | Admin user |
| --- | --- | --- |
| frontend login | yes | yes |
| Avatica login | yes | yes |
| own IBM i connection profiles | yes | yes |
| own active runtime connection | yes | yes |
| metadata import/refresh | yes, with active connection | yes, with active connection |
| virtual database authoring | object-scoped | yes |
| validate/compile/publish | object-scoped | yes |
| Avatica server start/stop | yes | yes |
| manual save/restore | object-scoped | yes |
| LeumitDB user management | no | yes |

## Connection profiles

Connection profiles are owner-only.

| Action | Owner | Other user | Admin |
|---|---:|---:|---:|
| `LIST` | yes | no | yes |
| `VIEW` | yes | no | yes, without password |
| `USE` | yes | no | no, unless explicit run-as-user support is added later |
| `CLONE` | no | no | no |
| `EDIT` | yes | no | yes, without reading old password |
| `DELETE` | yes | no | yes |
| `PUBLISH` | no | no | no |

## Metadata sets and L0 catalogs

Imported metadata facts are not user-owned objects. Metadata sets and L0 catalogs control visible organization and version selection.

| Action | Owner private/draft | Other private/draft | Owner public/published | Other public/published | Admin |
|---|---:|---:|---:|---:|---:|
| `LIST` | yes | no | yes | yes | yes |
| `VIEW` | yes | no | yes | yes | yes |
| `USE` | yes | no | yes | yes | yes |
| `CLONE` | yes | no | yes | yes | yes |
| `EDIT` | yes | no | yes | no | yes |
| `DELETE` | no | no | no | no | yes |
| `PUBLISH` | yes | no | yes | no | yes |

Default L0 catalog is visible/usable/clonable by all authenticated users and editable/publishable/deletable by admin only.

Publishing an L0 catalog must warn that published metadata is visible to authenticated users.

## Virtual databases

| Action | Private owner | Private other | Public owner | Public other | Admin |
|---|---:|---:|---:|---:|---:|
| `LIST` | yes | no | yes | yes | yes |
| `VIEW` | yes | no | yes | yes | yes |
| `USE` | yes | no | yes | yes | yes |
| `CLONE` | yes | no | yes | yes | yes |
| `EDIT` | yes | no | yes | no | yes |
| `DELETE` | yes | no | yes | no | yes |
| `PUBLISH` | yes | no | yes | no | yes |

Public VDB means visible and usable through Avatica by authenticated users.

Public VDB does not mean editable by authenticated users.

Draft VDB state is owner/admin only.

Compiled and running VDB runtime objects inherit access from the parent VDB/version.

## Function packs

Function-pack Java authoring is admin-only. Published versions are usable by authenticated users through VDB SQL.

| Action | Admin | Regular user |
|---|---:|---:|
| `LIST` | yes | published versions only |
| `VIEW` | yes | published function signatures only |
| `USE` | yes | yes, through VDB SQL |
| `CLONE` | yes | no |
| `EDIT` | yes | no |
| `DELETE` | yes | no |
| `PUBLISH` | yes | no |

Regular users do not open Java source editors and do not compile, publish, or retire function packs.

## Hide Or Disable

Frontend may hide inaccessible objects from lists.

Frontend disables actions when the user can access the object but the current state is missing.

Examples:

```text
Import metadata disabled when no active runtime connection exists.
Refresh metadata disabled when no active runtime connection exists.
Publish disabled until compile succeeds.
Edit disabled for public VDB not owned by current user.
```

Backend must still reject blocked commands if called directly.

## Curated resource

- [[ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope]]

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-002`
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

- [ ] AC-IRT-002-001: Permissions Model has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-002-002: Missing items `IR-06, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-002-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-002-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/01-product/permissions-model.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/01-product/permissions-model.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/01-product/permissions-model.md` plus row `IRT-002` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-002`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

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
| GF-IRT-002-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/CreateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-002-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-002-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/LoginResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-002-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UpdateUserRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-002-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/users/UserView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-002-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-002-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/users/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/users/spec]] | [[ApplicationShell/LeumitDB/04-contracts/users]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
