---
id: leumitdb-function-packs-pack
status: draft
kind: contract
owner: LeumitDB
sourceNote: ApplicationShell/LeumitDB/04-contracts/function-packs.md
contractKind:
  - schema
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
testingDeps: []
---

# LeumitDB Function Packs Pack

This pack defines admin-authored Java function packs and published versions usable from VDB SQL.

## Artifacts

- Requirements: [[ApplicationShell/LeumitDB/04-contracts/function-packs/requirements.md]]
- Pack schema: [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack.schema.json]]
- Version schema: [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack-version.schema.json]]
- Valid example: [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/valid-function-pack-version.json]]
- Invalid example: [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/invalid-user-authored.json]]
- Tests: [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/contract-tests.md]]

## Rules

- `authoringScope` is `admin`.
- `useVisibility` is `public` after publish.
- Source files are Java text documents edited through the shell code editor host.
- Exported functions declare SQL name, class, method, argument SQL types, return SQL type, and deterministic flag.
- Published versions are immutable and pinnable by compiled VDB artifacts.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `function-packs` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `codegen`
  - `examples`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: structurally ready for packet review after validators pass.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Function-pack Java and SQL authoring uses the shell CodeMirror host; language-specific validation belongs to the product contribution.
- Function-pack authoring is admin-only in the first contract version.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-048`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: function pack contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| function-packs contract validation | local contract-pack validation and consuming command/API checks | consuming frontend/backend handlers from linked specs | N/A in this note; consuming specs own runtime endpoints | local schema/example DTOs | generated DTO/registry types listed below | valid fixtures pass and consumers import stable DTOs | invalid fixtures fail with local schema/test evidence |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/function-packs/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/index.ts` | `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` | `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java` | `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java` | `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java` | `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/function-packs` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/function-packs --max-errors 120` |
| Function authoring/runtime boundary | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | function pack authoring consumers | Java source, exported function, or visibility changes require schemas, examples, and generated target layout to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/function-packs/examples/valid-function-pack-version.json`.

```json
{
  "id": "00000000-0000-4000-8000-000000000101",
  "functionPackId": "00000000-0000-4000-8000-000000000100",
  "versionNumber": 1,
  "status": "published",
  "compiledJarHash": "sha256:abc123",
  "sourceFiles": [
    {
      "path": "src/main/java/functions/ClaimsFunctions.java",
      "documentId": "function-pack:claims:ClaimsFunctions.java"
    }
  ],
  "exportedFunctions": [
    {
      "sqlName": "LDB_CLAIM_YEAR",
      "className": "functions.ClaimsFunctions",
      "methodName": "claimYear",
      "returnSqlType": "INTEGER",
      "argSqlTypes": ["DATE"],
      "deterministic": true
    }
  ]
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-048-001: The generated target paths for `function-packs` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-048-002: Local schemas/API/command manifests and valid/invalid fixtures for `function-packs` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-048-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/function-packs --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-048`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/function-packs` | [[ApplicationShell/LeumitDB/04-contracts/function-packs]]; source spec [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/requirements]] | requirements input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack-version.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/schemas/function-pack.schema.json]] | schema input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/invalid-user-authored.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/examples/valid-function-pack-version.json]] | fixture/example input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/contract-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/executable-checks]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs/tests/gap-closure-tests]] | contract test input for `LeumitDB/function-packs` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-048-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/ExportedFunction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-048-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPack.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-048-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/functionpacks/FunctionPackVersion.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-048-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/function-pack-commands.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-048-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/function-packs/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
