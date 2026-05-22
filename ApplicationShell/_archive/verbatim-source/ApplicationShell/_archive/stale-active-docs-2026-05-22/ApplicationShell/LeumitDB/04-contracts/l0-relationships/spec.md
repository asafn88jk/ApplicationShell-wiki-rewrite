---
id: leumitdb-l0-relationships-pack
status: draft
kind: contract
owner: LeumitDB
sourceNote: ApplicationShell/LeumitDB/04-contracts/l0-relationships.md
contractKind:
  - mixed
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/identity-reference-guidelines.md
testingDeps: []
---

# LeumitDB L0 Relationships Pack

This pack defines the saved L0 relationship shape used by Metadata Catalog and backend validation.

## Artifacts

- Requirements: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/requirements.md]]
- Relationship schema: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/schemas/l0-relationship.schema.json]]
- Collection schema: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/schemas/l0-relationship-collection.schema.json]]
- Examples: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/valid-l0-relationship.json]], [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/invalid-repeated-display-data.json]]
- Tests: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/contract-tests.md]]
- Open gaps: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/open-gaps.md]]

## Rules

- L0 relationships are global, not per metadata set.
- Persisted relationship records reference objects and columns by UUID.
- Data type checks resolve the current endpoint column records during validation.
- UI surfaces display relationships contextually from selected objects or graph edges; no FK set tree node is displayed.

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `l0-relationships` is a `- mixed` contract pack consumed through this folder, not by hidden assumptions.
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

- L0 relationship ids are UUID v4 values generated when the relationship is created.
- Global L0 relationships are stored once against the global metadata pool, not per metadata set.
- Relationship persistence DDL belongs to this pack and references source/target object UUIDs plus source/target column ids.
- IBM i/Db2 type compatibility is derived from the curated IBM i type-mapping resources before backend implementation.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-054`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: L0 relationship contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree]] and [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | Applies for semantic validation reports: Jena/SHACL findings map to [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] with `source: "jena-shacl"` and targets from [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]]. Shape files are local contract artifacts only when explicitly added by a future SHACL packet. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| l0-relationships contract validation | local contract-pack validation and consuming command/API checks | consuming frontend/backend handlers from linked specs | N/A in this note; consuming specs own runtime endpoints | local schema/example DTOs | generated DTO/registry types listed below | valid fixtures pass and consumers import stable DTOs | invalid fixtures fail with local schema/test evidence |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/l0-relationships/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts` | `ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java` | `ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java` | `ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/l0-relationships` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/l0-relationships --max-errors 120` |
| Identity/reference guidelines | [[ApplicationShell/LeumitDB/04-contracts/resources/guides/identity-reference-guidelines]] | relationship import/authoring consumers | Identity or display-data rules require schemas, examples, generated DTO paths, and graph validation mapping to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/valid-l0-relationship.json`.

```json
{
  "id": "8f456b7a-b0a1-4a79-a2fb-8c2f2e90a001",
  "kind": "FOREIGN_KEY",
  "sourceObjectId": "8f456b7a-b0a1-4a79-a2fb-8c2f2e90b101",
  "targetObjectId": "8f456b7a-b0a1-4a79-a2fb-8c2f2e90b102",
  "columnPairs": [
    {
      "ordinal": 1,
      "sourceColumnId": "8f456b7a-b0a1-4a79-a2fb-8c2f2e90c201",
      "targetColumnId": "8f456b7a-b0a1-4a79-a2fb-8c2f2e90c301"
    }
  ],
  "cardinality": "MANY_TO_ONE",
  "status": "valid"
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-054-001: The generated target paths for `l0-relationships` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-054-002: Local schemas/API/command manifests and valid/invalid fixtures for `l0-relationships` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-054-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/l0-relationships --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-054`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/l0-relationships` | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]]; source spec [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/requirements]] | requirements input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/schemas/l0-relationship-collection.schema.json]] | schema input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/schemas/l0-relationship.schema.json]] | schema input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/invalid-repeated-display-data.json]] | fixture/example input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/examples/valid-l0-relationship.json]] | fixture/example input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/contract-tests]] | contract test input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/executable-checks]] | contract test input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/tests/gap-closure-tests]] | contract test input for `LeumitDB/l0-relationships` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-054-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0Relationship.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-054-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/l0relationships/L0RelationshipColumnPair.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-054-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-054-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/l0-relationships/view-model-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec]] | [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
