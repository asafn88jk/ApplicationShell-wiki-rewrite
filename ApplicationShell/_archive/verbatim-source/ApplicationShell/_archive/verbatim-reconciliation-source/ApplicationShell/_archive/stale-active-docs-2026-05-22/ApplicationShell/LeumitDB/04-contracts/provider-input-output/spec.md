---
id: leumitdb-provider-input-output-pack
status: draft
kind: contract
owner: LeumitDB
contractKind: schema
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/provider-input-output.md
  - ApplicationShell/LeumitDB/04-contracts/handoffs.md
  - ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract.md
testingDeps:
  - backend provider gateway
  - proposal preview/apply commands
---

# LeumitDB Provider Input Output Contract Pack

This pack defines the product-specific provider request/result envelope used before a handoff proposal is previewed or applied.

## Artifacts

- Requirements: [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/requirements.md]]
- `schemas/provider-request.schema.json` validates redacted backend-built provider input.
- `schemas/provider-result.schema.json` validates provider output as messages plus one proposed change group.
- `examples/valid-provider-request-metadata.json` covers metadata graph context.
- `examples/valid-provider-result-virtual-database.json` covers proposed virtual database changes.
- `examples/invalid-provider-result-direct-save.json` proves providers cannot mutate saved data directly.
- `tests/contract-cases.yaml` and `tests/contract-tests.md` define provider boundary checks.

## Product rules

- Backend builds provider inputs from current primary/secondary selection and redacted context.
- Provider output becomes one proposed change group after backend shape checks.
- No provider result can directly change saved LeumitDB data.
- Secrets are references or redacted summaries; credentials are not provider input.

## Related contracts

- [[ApplicationShell/LeumitDB/04-contracts/handoffs]]
- [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]]

## Contract Hardening Checklist

- Owner: LeumitDB.
- Boundary: `provider-input-output` is a `schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `examples`
  - `open-gaps.md`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Provider capability names are product-prefixed strings such as `leumitdb.fixValidationIssue`.
- Context snapshot size limit is 256 KiB per provider call unless an implementation packet narrows it.
- Artifacts from provider calls are retained only with the operation record.
- Proposal diff paths use JSON Pointer grammar.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-062`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: provider input/output contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | Applies for semantic validation reports: Jena/SHACL findings map to [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] with `source: "jena-shacl"` and targets from [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]]. Shape files are local contract artifacts only when explicitly added by a future SHACL packet. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| provider handoff flow | start provider request, preview proposal, apply/discard | handoff review surface handlers | provider gateway and proposal apply command | provider request / handoff request DTO | provider result / handoff result DTO | proposal appears in review surface before any saved-data change | invalid selection, direct mutation, provider error, or validation issue blocks apply |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/provider-input-output/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| N/A | no `codegen/target-files.md` or `codegen/targets.yaml` declares generated output for this pack | N/A | Add a local codegen manifest in a future packet before creating generated files; handwritten consumers must stay outside generated roots. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/provider-input-output/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/provider-input-output` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/provider-input-output --max-errors 120` |
| SemanticShell handoff/provider contracts | [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]] | provider request/result bridge | Provider capability or proposal shape changes require handoffs, validation issues, and review surfaces to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/provider-input-output/examples/valid-provider-request-metadata.json`.

```json
{
  "requestId": "provider-request:metadata:001",
  "providerCapability": "leumitdb.metadata.assist",
  "intent": "normalize-metadata",
  "primarySelection": {
    "activityId": "metadataCatalog.activity",
    "nodeKind": "metadataSet",
    "nodeId": "33333333-3333-4333-8333-333333333333"
  },
  "secondarySelection": {
    "surfaceKind": "graph",
    "bindingId": "metadataSet.graph",
    "targetKind": "metadataObject",
    "targetId": "importedTable:claims.claim_header"
  },
  "userContext": {
    "userId": "11111111-1111-4111-8111-111111111111",
    "activeConnectionProfileId": "22222222-2222-4222-8222-222222222222"
  },
  "contextSnapshot": {
    "surfaceBindingId": "metadataSet.graph",
    "nodeSummary": {
      "metadataSetName": "Claims Metadata"
    },
    "metadataSetInputs": [
      "CLAIMS.CLAIM_HEADER",
      "CLAIMS.CLAIM_LINE"
    ],
    "validationIssues": []
  },
  "inputArtifacts": [
    {
      "artifactKind": "blockingIssue",
      "contentRef": "blockingIssue:missing-fk:001"
    }
  ]
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-062-001: The generated target paths for `provider-input-output` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-062-002: Local schemas/API/command manifests and valid/invalid fixtures for `provider-input-output` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-062-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/provider-input-output --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-062`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/provider-input-output` | [[ApplicationShell/LeumitDB/04-contracts/provider-input-output]]; source spec [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/requirements]] | requirements input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/schemas/provider-request.schema.json]] | schema input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/schemas/provider-result.schema.json]] | schema input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/examples/invalid-provider-result-direct-save.json]] | fixture/example input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/examples/valid-provider-request-metadata.json]] | fixture/example input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/examples/valid-provider-result-virtual-database.json]] | fixture/example input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/tests/contract-cases.yaml]] | contract test input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/tests/contract-tests]] | contract test input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/tests/executable-checks]] | contract test input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/tests/gap-closure-tests]] | contract test input for `LeumitDB/provider-input-output` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-062-001 | N/A | Direct dependency `LeumitDB/provider-input-output` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]] | [[ApplicationShell/LeumitDB/04-contracts/provider-input-output]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
