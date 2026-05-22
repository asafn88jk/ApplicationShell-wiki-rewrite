---
id: leumitdb-state-and-events-pack
status: draft
kind: contract
owner: LeumitDB
sourceNote: ApplicationShell/LeumitDB/04-contracts/state-and-events.md
contractKind:
  - schema
implementationDeps: []
testingDeps: []
---

# LeumitDB State And Events Pack

This pack defines query key, primary selection, and product event schemas for [[ApplicationShell/LeumitDB/04-contracts/state-and-events]].

## Artifacts

- Requirements: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/requirements.md]]
- Query key schema: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/query-key.schema.json]]
- Primary selection schema: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/primary-selection.schema.json]]
- Product event schema: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/product-event.schema.json]]
- Examples: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-product-event.json]], [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-query-key.json]], [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/invalid-product-event-password.json]]
- Tests: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/contract-tests.md]]
- Open gaps: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/open-gaps.md]]

## Rules

- Query keys identify loaded backend data in the frontend server state cache.
- Selection ids identify UI focus and shell selection only.
- Events notify shell parts after commands; they do not carry saved objects, metadata object bodies, or passwords.
- Saved data changes still go through backend commands or explicitly declared APIs.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `state-and-events` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `codegen`
  - `examples`
  - `open-gaps.md`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Frontend query keys are the second segment of `LeumitDBQueryKey` and changed-resource names must match those values.
- Operation events reach the frontend through the operation SSE channel and update panel/overlay state by operation id.
- Secondary selection schemas are owned by surface-binding packs and referenced by state consumers.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-066`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: state and event contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]]. |
| Backend/runtime behavior | N/A: no backend service, controller, repository, migration, or generated backend DTO is owned by this contract note. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| state-and-events contract validation | local contract-pack validation and consuming command/API checks | consuming frontend/backend handlers from linked specs | N/A in this note; consuming specs own runtime endpoints | local schema/example DTOs | generated DTO/registry types listed below | valid fixtures pass and consumers import stable DTOs | invalid fixtures fail with local schema/test evidence |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Query keys and product events | frontend server-state cache and event bus | activity bootstrap or command result | query invalidation/event publish | frontend runtime state | command result/logout/activity switch | state/event contract tests |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts` | `ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/state-and-events` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/state-and-events --max-errors 120` |
| SemanticShell state and event contracts | [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] and [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | query cache and product event consumers | Event or query-key changes require frontend caches, generated targets, and E2E assertions to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-product-event.json`.

```json
{
  "type": "leumitdb.metadata.import.started",
  "metadataSetId": "33333333-3333-4333-8333-333333333333",
  "operationId": "operation-import-001"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-066-001: The generated target paths for `state-and-events` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-066-002: Local schemas/API/command manifests and valid/invalid fixtures for `state-and-events` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-066-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/state-and-events/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/state-and-events --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-066`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/state-and-events` | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]; source spec [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/requirements]] | requirements input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/primary-selection.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/product-event.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/query-key.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/invalid-product-event-password.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-product-event.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-query-key.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/contract-tests]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/executable-checks]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/gap-closure-tests]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-066-001 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-066-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
