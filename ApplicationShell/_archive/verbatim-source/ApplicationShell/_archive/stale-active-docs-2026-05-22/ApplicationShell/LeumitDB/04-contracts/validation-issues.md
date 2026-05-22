---
id: leumitdb-validation-issues
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide.md
testingDeps: []
---

# Validation Issues

LeumitDB validation issues use SemanticShell issue shape with product-specific frontend targets.

The cold implementation pack is [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]]. It contains:

- validation issue and target JSON Schemas;
- examples for code range and table cell issues;
- invalid examples and contract tests;
- open gaps for exact rule ids and SHACL mapping files.

## Preserved rules

- Jena/SHACL findings map to frontend targets before command results are returned.
- Compile and publish validate before execution.
- Targets cover explorer nodes, graph nodes/edges/handles, code ranges, table rows/cells, form fields, panel rows, metadata objects, and virtual database objects.

## Pack links

- [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/contract-tests]]

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-075`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: validation issue contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/validation-issues]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | Applies as binding/routing data only; this file renders no controls. Concrete controls, selectors, focus behavior, and shell placement are carried by [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]] and [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | Applies for semantic validation reports: Jena/SHACL findings map to [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] with `source: "jena-shacl"` and targets from [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]]. Shape files are local contract artifacts only when explicitly added by a future SHACL packet. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| validation issue routing | product-rule or Jena/SHACL report returned by command/API | issue focus handlers in Panel/editor/table/graph | validation service or command runtime | validation report / product-rule context | `ValidationIssue` with `ValidationTarget` | UI focuses target and blocks unsafe apply when severity is error | unsupported target kind or malformed code fails contract tests |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/validation-issues/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts` | `ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java` | `ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files.md` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/validation-issues` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/validation-issues --max-errors 120` |
| Jena/SHACL report shape and product-rule issue routing | local validation issue/target schemas | validation result consumers | Issue target or source changes require SHACL mapping, command results, and frontend focus behavior to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-code-range-issue.json`.

```json
{
  "severity": "error",
  "code": "leumitdb.validation.missingObject",
  "message": "SQL references imported object BILLING.CLAIMS that is not in the selected metadata set.",
  "source": "jena-shacl",
  "target": {
    "kind": "codeRange",
    "activityId": "virtualDatabases.activity",
    "objectId": "77777777-7777-4777-8777-777777777777",
    "range": {
      "startLine": 12,
      "startColumn": 8,
      "endLine": 12,
      "endColumn": 22
    }
  }
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-075-001: The generated target paths for `validation-issues` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-075-002: Local schemas/API/command manifests and valid/invalid fixtures for `validation-issues` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-075-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/validation-issues.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/validation-issues --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-075`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/validation-issues` | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]; source spec [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/requirements]] | requirements input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] | schema input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]] | schema input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/invalid-target-kind.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-code-range-issue.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-table-cell-warning.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/contract-tests]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/executable-checks]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/gap-closure-tests]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-075-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-075-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-075-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
