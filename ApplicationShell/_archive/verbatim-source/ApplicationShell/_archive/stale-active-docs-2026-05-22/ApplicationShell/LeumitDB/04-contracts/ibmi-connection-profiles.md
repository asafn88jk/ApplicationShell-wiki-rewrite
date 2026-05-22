---
id: leumitdb-ibmi-connection-profiles-contract
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide.md
testingDeps: []
---

# IBM i Connection Profiles

```ts
type IbmiConnectionProfile = {
  id: uuid
  ownerUserId: uuid
  ownerUsername: string // display/login attribute
  name: string
  host: string
  defaultSchema: string
  tlsEnabled: boolean
  ibmiUsername: string
  ibmiPasswordEncrypted: string
}
```

Frontend responses may show:

```ts
type IbmiConnectionProfileView = {
  id: uuid
  ownerUserId: uuid
  ownerUsername: string // display/login attribute
  name: string
  host: string
  defaultSchema: string
  tlsEnabled: boolean
  ibmiUsername: string
  passwordSet: boolean
  activeRuntimeConnection: boolean
}
```

Rules:

- connection profiles are per LeumitDB user and persist `ownerUserId`;
- profile name is unique per LeumitDB user; Avatica URL lookup may still select a profile by name in the authenticated user scope;
- `name`, `host`, `defaultSchema`, `tlsEnabled`, `ibmiUsername`, and IBM i password are required for a usable profile;
- IBM i password is encrypted at rest;
- IBM i password is never returned by API;
- no custom port field;
- `tlsEnabled=false` uses IBM i port 8471;
- `tlsEnabled=true` uses IBM i port 9471.

Active runtime connection is not stored globally. It is current-user runtime state.

## Resources

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide]]

## Contract pack

Pilot-quality artifacts live under [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]].

- Schemas: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/CreateConnectionProfileRequest.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/UpdateConnectionProfileRequest.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectionProfileView.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectProfileRequest.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ActiveRuntimeConnectionView.schema.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ErrorResponse.schema.json]].
- API: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml]] covers owned profile CRUD, test, connect, disconnect, and current-active lookup.
- Commands: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/commands/connection-profile.commands.yaml]] declares create/update/delete/test/connect/disconnect command behavior.
- Persistence: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql]] enforces unique `(owner_user_id, name)` and encrypted password storage; [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/rules.md]] documents no custom port and runtime-only active connection state.
- Examples/tests/codegen: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/create-prod.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-with-custom-port.json]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/contract-test-notes.md]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/typescript-dtos.target.ts]], [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/java-dtos.target.java]].
- Unknowns are tracked in [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/open-gaps.md]].

## Purpose

Define the boundary model for IBM i Connection Profiles.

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

Disposition: `satisfied` for `IRT-053`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: IBM i connection profile contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] and [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| connection profile API/commands | profile CRUD, test, connect, disconnect | generated API client plus Connections activity handlers | `/api/leumitdb/connection-profiles`, `/current-active`, `/{connectionProfileId}/test`, `/{connectionProfileId}/connect`, `/disconnect` | `CreateConnectionProfileRequest`, `UpdateConnectionProfileRequest`, `ConnectProfileRequest` | `ConnectionProfileView`, `ActiveRuntimeConnectionView`, `ErrorResponse` | profile list/runtime connection refreshes | typed profile validation/auth/JT400 errors; no password echo |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Connection profiles | backend saved data | per-user profile CRUD | profile REST/API and commands | connection profile table with encrypted password | profile update/delete/user deletion | profile API contract tests |
| Active runtime connection | backend session/runtime state | connect command/API | connect/disconnect/test handlers | runtime-only state | disconnect/logout/server restart | operation overlay and profile tests |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/api.ts` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/UpdateConnectionProfileRequest.java` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ErrorResponse.java` | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles --max-errors 120` |
| IBM i / JT400 JDBC runtime | backend runtime dependency and [[ApplicationShell/LeumitDB/04-contracts/resources/ibmi/connection-process-and-ports]] | connection profile test/connect commands | Driver, port, TLS, or credential-storage changes require profile schemas, API, commands, examples, and no-secret tests to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/active-runtime-connection.json`.

```json
{
  "userId": "11111111-1111-4111-8111-111111111111",
  "username": "asaf",
  "connectionProfileId": "22222222-2222-4222-8222-222222222222",
  "connectionProfileName": "PROD"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-053-001: The generated target paths for `ibmi-connection-profiles` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-053-002: Local schemas/API/command manifests and valid/invalid fixtures for `ibmi-connection-profiles` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-053-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-053`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/ibmi-connection-profiles` | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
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
| GF-IRT-053-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ErrorResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-006 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/UpdateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-053-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
