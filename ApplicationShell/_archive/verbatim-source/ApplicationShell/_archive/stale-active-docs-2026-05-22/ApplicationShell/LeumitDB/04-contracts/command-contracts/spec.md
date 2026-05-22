---
id: leumitdb-command-contracts-pack
status: draft
kind: contract
owner: LeumitDB
sourceNote: ApplicationShell/LeumitDB/04-contracts/command-contracts.md
contractKind:
  - schema
  - command
implementationDeps: []
testingDeps: []
---

# LeumitDB Command Contracts Pack

This pack makes the per-command declaration format machine-checkable for [[ApplicationShell/LeumitDB/04-contracts/command-contracts]].

## Artifacts

- Requirements: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/requirements.md]]
- Declaration schema: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/schemas/command-contract.schema.json]]
- Registry schema: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/schemas/command-contract-registry.schema.json]]
- Declarations: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/commands/command-contracts.yaml]]
- Examples: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/examples/valid-command-contract.json]], [[ApplicationShell/LeumitDB/04-contracts/command-contracts/examples/invalid-command-contract-missing-result-targets.json]]
- Tests: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/tests/contract-tests.md]]
- Open gaps: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/open-gaps.md]]

## Rules

- A command contract declares purpose, input summary, validation summary, changed frontend resources, result targets, and operation overlay requirement.
- It does not create new command ids; ids must be present in [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]].
- Jena validation is required before compile/publish.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `command-contracts` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `codegen`
  - `commands`
  - `examples`
  - `open-gaps.md`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Every command declaration names payload schema or `payloadKind: none` in the commands pack.
- Preview support is explicit per command: `none`, `validate-only`, or `proposal`.
- Changed frontend resources use the query-key names from `state-and-events`.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-042`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: command declaration contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | Applies for semantic validation reports: Jena/SHACL findings map to [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] with `source: "jena-shacl"` and targets from [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]]. Shape files are local contract artifacts only when explicitly added by a future SHACL packet. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| LeumitDB command runtime | toolbar/context/menu/lifecycle command dispatch | command registry and activity handlers | SemanticShell command runtime or explicit REST API where specified | `CommandRequest` / command-specific payload | `CommandResult` with result targets and issues | declared frontend resources refresh and result targets update | invalid id, permission, validation, or backend errors return typed command result |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/command-contracts/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts` | `ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java` | `ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/command-contracts` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/command-contracts --max-errors 120` |
| SemanticShell command runtime | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | command contract registry | Command envelope changes require command registry, result routing, and validation issue mapping to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/command-contracts/examples/valid-command-contract.json`.

```json
{
  "id": "compileVirtualDatabase",
  "purpose": "Manage virtual database authoring, SQL objects, relationships, field mappings, validation, compile/publish, proposals, handoffs, and save/restore.",
  "payloadKind": "typedSummary",
  "inputSummary": "Request DTO: CompileVirtualDatabaseCommandRequest(virtualDatabaseId, mode, validationScope); optional SemanticShell primary/secondary selection may supply the target virtual database when omitted.",
  "validationSummary": "Validate payload envelope, command id, current user authorization, referenced ids, and product rules before saved-data changes. Compile and publish additionally run Jena validation before execution.",
  "changedFrontendResources": [
    "virtualDatabases",
    "virtualDatabaseTree",
    "surfaceModel"
  ],
  "resultTargets": [
    "operation overlay",
    "Panel",
    "toast"
  ],
  "dispatchBoundary": "SemanticShell command runtime",
  "operationOverlay": true,
  "activeRuntimeConnectionRequired": false,
  "persistenceBoundary": "command-runtime-or-explicit-api-where-specified"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-042-001: The generated target paths for `command-contracts` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-042-002: Local schemas/API/command manifests and valid/invalid fixtures for `command-contracts` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-042-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/command-contracts/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/command-contracts --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-042`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/command-contracts` | [[ApplicationShell/LeumitDB/04-contracts/command-contracts]]; source spec [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/requirements]] | requirements input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/schemas/command-contract-registry.schema.json]] | schema input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/schemas/command-contract.schema.json]] | schema input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/commands/command-contracts.yaml]] | command catalog input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/examples/invalid-command-contract-missing-result-targets.json]] | fixture/example input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/examples/valid-command-contract.json]] | fixture/example input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/tests/contract-tests]] | contract test input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/tests/executable-checks]] | contract test input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts/tests/gap-closure-tests]] | contract test input for `LeumitDB/command-contracts` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-042-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commandcontracts/CommandContractRegistry.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] | [[ApplicationShell/LeumitDB/04-contracts/command-contracts]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-042-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/command-registry.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] | [[ApplicationShell/LeumitDB/04-contracts/command-contracts]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-042-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/command-contracts/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec]] | [[ApplicationShell/LeumitDB/04-contracts/command-contracts]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
