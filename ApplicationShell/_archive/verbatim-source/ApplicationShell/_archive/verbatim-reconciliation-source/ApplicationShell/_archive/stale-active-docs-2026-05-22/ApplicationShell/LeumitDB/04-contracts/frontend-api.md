---
id: leumitdb-frontend-api-contract
status: draft
kind: contract
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Frontend API

## Boundary correction — shell-owned user administration — 2026-05-21

This LeumitDB facade keeps login/logout/current-user host adapter endpoints only. Base user administration endpoints are specified and owned by [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] under `/api/semantic-shell/users`.

Required endpoints:

```text
POST /api/leumitdb/login
POST /api/leumitdb/logout
GET  /api/leumitdb/me


GET  /api/leumitdb/connection-profiles
GET  /api/leumitdb/connection-profiles/{connectionProfileId}
POST /api/leumitdb/connection-profiles
PUT  /api/leumitdb/connection-profiles/{connectionProfileId}
DELETE /api/leumitdb/connection-profiles/{connectionProfileId}
POST /api/leumitdb/connection-profiles/{connectionProfileId}/test
POST /api/leumitdb/connection-profiles/{connectionProfileId}/connect
POST /api/leumitdb/connection-profiles/disconnect

GET  /api/leumitdb/status
GET  /api/leumitdb/virtual-databases
GET  /api/leumitdb/virtual-databases/{id}/tree
GET  /api/leumitdb/objects/{id}
GET  /api/leumitdb/objects/{id}/surface/{surfaceHostId}

POST /api/leumitdb/commands

GET  /api/leumitdb/proposals/current
GET  /api/leumitdb/saved-states
```

Password rule:

Never return password values from API responses.

## Contract pack

Artifacts live under [[ApplicationShell/LeumitDB/04-contracts/frontend-api]].

- API boundary: [[ApplicationShell/LeumitDB/04-contracts/frontend-api/api/openapi.yaml]] composes login/session host adapter and connection profile endpoints; shell user administration endpoints live in [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]].
- Schema/example: [[ApplicationShell/LeumitDB/04-contracts/frontend-api/schemas/FrontendApiError.schema.json]] and [[ApplicationShell/LeumitDB/04-contracts/frontend-api/examples/frontend-api-smoke-sequence.yaml]].
- Tests/codegen: [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/frontend-api-contract-test-notes.md]] and [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]].
- Unknowns are tracked in [[ApplicationShell/LeumitDB/04-contracts/frontend-api/open-gaps.md]].

## Purpose

Define the boundary model for Frontend API.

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

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-047`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: frontend REST/API facade contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/frontend-api]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]] and [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| frontend API facade | shell bootstrap, session/profile/status/command calls | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts` | local OpenAPI paths under `ApplicationShell/LeumitDB/04-contracts/frontend-api/api/openapi.yaml` | owning pack DTOs | owning pack response DTOs | generated client composes owning packs | facade rejects unknown Lane-E endpoints and typed API errors |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/frontend-api/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts` | `ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts` | `ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts` | `ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/frontend-api` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/frontend-api --max-errors 120` |
| LeumitDB REST API facade | local OpenAPI in this pack | frontend API client module | Endpoint shape changes require generated API client targets and owning contract packs to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/frontend-api/examples/frontend-api-smoke-sequence.yaml`.

```yaml
name: lane-e-frontend-api-smoke
steps:
  - request: POST /api/leumitdb/login
    body: { username: asaf, password: secret }
    expect: 200
  - request: GET /api/leumitdb/me
    expect: 200
  - request: POST /api/leumitdb/connection-profiles
    body:
      name: PROD
      host: ibmi.example.local
      defaultSchema: BILLING
      tlsEnabled: true
      ibmiUsername: IBMUSER
      ibmiPassword: ibm-secret
    expect: 201
    mustNotContain:
      - ibmiPassword
      - ibmiPasswordEncrypted
  - request: POST /api/leumitdb/connection-profiles/PROD/connect
    body: {}
    expect: 200
  - request: GET /api/leumitdb/connection-profiles/current-active
    expect: 200
  - request: POST /api/leumitdb/connection-profiles/disconnect
    expect: 204
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-047-001: The generated target paths for `frontend-api` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-047-002: Local schemas/API/command manifests and valid/invalid fixtures for `frontend-api` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-047-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/frontend-api.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/frontend-api --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-047`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/frontend-api` | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]]; source spec [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]] | requirements input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/schemas/FrontendApiError.schema.json]] | schema input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/api/openapi.yaml]] | OpenAPI input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/examples/frontend-api-smoke-sequence.yaml]] | fixture/example input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/executable-checks]] | contract test input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/frontend-api-contract-test-notes]] | contract test input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api/tests/gap-closure-tests]] | contract test input for `LeumitDB/frontend-api` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-047-001 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-047-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-047-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-047-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
