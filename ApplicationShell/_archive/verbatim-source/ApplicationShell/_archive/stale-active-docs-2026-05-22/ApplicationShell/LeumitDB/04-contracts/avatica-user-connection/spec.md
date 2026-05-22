---
id: leumitdb-avatica-user-connection-contract-pack
status: draft
kind: contract
owner: LeumitDB
contractKind:
  - schema
sourceNote: ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
implementationDeps: []
testingDeps: []
---

# Avatica User Connection Contract Pack

## Purpose

Define the external JDBC client connection contract and how Avatica credentials map to LeumitDB user credentials and selected IBM i profile.

## Artifacts

- `codegen/`
- `examples/`
- `open-gaps.md`
- [requirements.md](requirements.md)
- `rules/`
- `schemas/`
- `tests/`

## Contract rules

- Avatica username/password authenticate the LeumitDB user.
- Preferred examples pass LeumitDB credentials through JDBC properties or tool fields, not copied URLs containing passwords.
- The URL selects published virtual database id and connection profile name.
- IBM i credentials come only from the selected saved profile.

## Checks

- JSON schemas parse and validate the examples in this pack.
- API or command artifacts are checked by the contract-pack validator when present.
- Test notes list implementation and E2E expectations without mocks.
- Open gaps list decisions not fixed by current specs.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `avatica-user-connection` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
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
  - `rules`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Client helper examples live in the Avatica contract pack until a package is created; generated helper output targets `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/**`.
- Avatica dependency version is a backend Maven property named `avatica.version`; packets must pin it in `ApplicationShell/backend/pom.xml` before compiling the endpoint.
- Management UI shows copyable JDBC URL and separate username/password fields; IBM i profile credentials are never copied there.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-040`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: Avatica user connection contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] and [[ApplicationShell/LeumitDB/05-frontend/management-screens]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Avatica JDBC connection boundary | external JDBC client opens connection | JDBC tool/client or management copy helper | `/avatica/{virtualDatabaseId}/{connectionProfileName}` Avatica endpoint | URL parts / JDBC properties | connection accepted or typed Avatica error | backend loads published VDB and owned IBM i profile after LeumitDB auth | `AVATICA_BAD_URL`, `AVATICA_LOGIN_FAILED`, `AVATICA_PROFILE_NOT_FOUND`, `AVATICA_VDB_NOT_PUBLISHED` |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Avatica client credential properties | external JDBC client and backend authenticator | tool fields or JDBC `Properties` | Avatica BASIC auth request | ephemeral request only | new JDBC connection | contract examples and Avatica login checks |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection --max-errors 120` |
| Calcite Avatica remote driver | backend Maven property `avatica.version` | Avatica JDBC client examples | Version or auth property changes require examples and generated helper DTOs to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml`.

```yaml
driverClass: org.apache.calcite.avatica.remote.Driver
preferred:
  jdbcUrl: jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC
  userProperty: avatica_user
  user: asaf
  passwordProperty: avatica_password
  passwordFromEnvironment: LEUMITDB_PASSWORD
discouragedScrubbedFixtureOnly:
  urlWithPasswordPlaceholder: jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=${LEUMITDB_PASSWORD}
notes:
  - User/password fields are LeumitDB credentials.
  - Prefer separate JDBC properties or tool fields instead of copying a URL containing a password.
  - All-in-one URLs with avatica_password are for scrubbed local fixtures only.
  - IBM i credentials are selected from the named owned connection profile on the backend.
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-040-001: The generated target paths for `avatica-user-connection` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-040-002: Local schemas/API/command manifests and valid/invalid fixtures for `avatica-user-connection` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-040-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-040`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/avatica-user-connection` | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/requirements]] | requirements input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/schemas/AvaticaJdbcConnection.schema.json]] | schema input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml]] | fixture/example input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/executable-checks]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-040-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-040-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
