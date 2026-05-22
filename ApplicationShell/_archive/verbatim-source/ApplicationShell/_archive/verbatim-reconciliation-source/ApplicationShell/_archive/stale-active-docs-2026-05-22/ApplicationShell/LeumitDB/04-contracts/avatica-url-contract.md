---
id: leumitdb-avatica-url-contract
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide.md
testingDeps: []
---

# Avatica URL Contract

External JDBC clients connect to LeumitDB using Avatica.

URL shape:

```text
jdbc:avatica:remote:url=http://{host}:{port}/avatica/{virtualDatabaseId}/{connectionProfileName};serialization=protobuf;authentication=BASIC;avatica_user={leumitdbUser};avatica_password={leumitdbPassword}
```

Examples:

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/labdb/TS;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=secret
jdbc:avatica:remote:url=http://localhost:8765/avatica/labdb/PR;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=secret
jdbc:avatica:remote:url=http://localhost:8765/avatica/billingdb/HD;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=secret
```

Path parameters:

- `virtualDatabaseId` selects the published virtual database.
- `connectionProfileName` selects one IBM i connection profile owned by the LeumitDB user.

Avatica credentials:

- `avatica_user` is the LeumitDB username.
- `avatica_password` is the LeumitDB password.

IBM i credentials:

- IBM i username/password is read from the selected IBM i connection profile.
- IBM i credentials are not passed in the Avatica URL.

Server behavior:

```text
Avatica request
  -> authenticate LeumitDB username/password
  -> parse /avatica/{virtualDatabaseId}/{connectionProfileName}
  -> load published virtual database
  -> load selected user's IBM i connection profile
  -> create Calcite execution context
  -> table adapters use selected IBM i connection profile
```

Reject connection when:

- LeumitDB user/password is invalid;
- LeumitDB user is disabled;
- virtualDatabaseId is not published;
- connectionProfileName does not exist for that LeumitDB user;
- IBM i profile connection fails;
- Calcite model cannot load.

## User-Facing Examples

See [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md]].

## Resources

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide]]

## Contract pack

Artifacts live under [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]].

- Schema: [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/schemas/AvaticaUrlParts.schema.json]] captures the URL components without IBM i credential fields.
- Rules/examples: [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/rules/avatica-url-rules.md]], [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/valid/claims-prod.url.txt]], [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/valid/claims-prod-parts.json]], and invalid examples under [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/invalid]].
- Tests/codegen: [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/contract-test-notes.md]] and [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]].
- Unknowns are tracked in [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/open-gaps.md]].

## Purpose

Define the boundary model for Avatica URL Contract.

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

Disposition: `satisfied` for `IRT-038`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: Avatica URL contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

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
| Avatica URL parts | third-party JDBC request / backend Avatica parser | incoming JDBC URL | URL parser and generated DTO consumers | ephemeral request only | new JDBC connection | contract examples and Avatica smoke checks |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java` | `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/avatica-url-contract --max-errors 120` |
| Calcite Avatica remote driver | backend Maven property `avatica.version` | Avatica endpoint and JDBC helpers | Version or URL parsing changes require URL examples, schema, generated targets, and Avatica smoke checks to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/valid/claims-prod-parts.json`.

```json
{
  "serverUrl": "http://localhost:8765",
  "virtualDatabaseId": "claims",
  "connectionProfileName": "PROD",
  "serialization": "protobuf",
  "authentication": "BASIC",
  "credentialTransport": "jdbcProperties"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-038-001: The generated target paths for `avatica-url-contract` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-038-002: Local schemas/API/command manifests and valid/invalid fixtures for `avatica-url-contract` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-038-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/avatica-url-contract --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-038`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/avatica-url-contract` | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]] | requirements input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/schemas/AvaticaUrlParts.schema.json]] | schema input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/valid/claims-prod-parts.json]] | fixture/example input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/executable-checks]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-038-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-038-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
