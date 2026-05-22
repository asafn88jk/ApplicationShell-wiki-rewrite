---
id: leumitdb-frontend-api-contract-pack
status: draft
kind: contract
owner: LeumitDB
contractKind:
  - schema
  - api
sourceNote: ApplicationShell/LeumitDB/04-contracts/frontend-api.md
implementationDeps: []
testingDeps: []
---

# Frontend API Contract Pack

## Purpose

Define the LeumitDB frontend API envelope, composed OpenAPI entrypoint, smoke sequence, tests, and generated client targets.

## Artifacts

- `api/`
- `codegen/`
- `examples/`
- `open-gaps.md`
- [requirements.md](requirements.md)
- `schemas/`
- `tests/`

## Contract rules

- Frontend API responses use typed error envelopes.
- Password values never appear in API responses.
- Endpoint-specific payload schemas stay in the owning contract pack.

## Checks

- JSON schemas parse and validate the examples in this pack.
- API or command artifacts are checked by the contract-pack validator when present.
- Test notes list implementation and E2E expectations without mocks.
- Open gaps list decisions not fixed by current specs.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `frontend-api` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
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
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Frontend API endpoint schemas link to owning contract packs instead of duplicating field definitions.
- Frontend calls use the Spring Security server-side HTTP session and `leumitdb_session` cookie.
- Current active runtime connection is exposed by an explicit current-user endpoint.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-046`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: frontend REST/API facade contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]] and [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| frontend API facade | shell bootstrap, user/profile/admin/status/command calls | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts` | local OpenAPI paths under `ApplicationShell/LeumitDB/04-contracts/frontend-api/api/openapi.yaml` | owning pack DTOs | owning pack response DTOs | generated client composes owning packs | facade rejects unknown Lane-E endpoints and typed API errors |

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

- [ ] AC-IRT-046-001: The generated target paths for `frontend-api` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-046-002: Local schemas/API/command manifests and valid/invalid fixtures for `frontend-api` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-046-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/frontend-api/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/frontend-api --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-046`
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
| GF-IRT-046-001 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-046-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-046-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-046-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api/spec]] | [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
