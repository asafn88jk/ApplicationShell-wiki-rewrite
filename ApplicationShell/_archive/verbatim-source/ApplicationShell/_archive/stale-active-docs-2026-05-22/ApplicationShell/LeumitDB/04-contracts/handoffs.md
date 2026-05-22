---
id: leumitdb-handoffs
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md
testingDeps: []
---

# Handoffs

This note is the readable index for the contract pack at [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec.md|handoffs/spec]].

## Pack summary

The pack provides handoff manifest/request/proposal/result schemas, examples, and tests for proposal lifecycle and no settings selections.

## Artifacts

- [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec.md|handoffs/spec]]
- `ApplicationShell/LeumitDB/04-contracts/handoffs/schemas`
- `ApplicationShell/LeumitDB/04-contracts/handoffs/examples`
- `ApplicationShell/LeumitDB/04-contracts/handoffs/tests`
- [[ApplicationShell/LeumitDB/04-contracts/handoffs/open-gaps|open-gaps]]

## Contract stance

- LeumitDB carries product-specific node, surface, provider, and handoff shapes.
- SemanticShell contracts remain product-neutral and are linked from the pack.
- Unknowns are recorded in the pack `open-gaps.md` rather than being treated as implementation behavior.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-051`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: provider handoff contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/handoffs]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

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
| Contract schema/example data | contract pack | `ApplicationShell/LeumitDB/04-contracts/handoffs/` artifacts | contract validation and generated target checks | checked-in contract files; generated roots only after generator support lands | schema/API/command manifest change | pack contract tests and codegen check |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| N/A | no `codegen/target-files.md` or `codegen/targets.yaml` declares generated output for this pack | N/A | Add a local codegen manifest in a future packet before creating generated files; handwritten consumers must stay outside generated roots. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/handoffs/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/handoffs` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/handoffs --max-errors 120` |
| SemanticShell handoff proposal contract | [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]] | handoff review/apply consumers | Provider proposal shape changes require handoff, provider I/O, validation issue, and UI review surfaces to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/handoffs/examples/valid-handoff-proposal.json`.

```json
{
  "id": "proposal:claims-vdb:001",
  "handoffOperationId": "handoff-op:001",
  "handoffId": "leumitdb.propose-virtual-database-change",
  "title": "Add claims member summary view",
  "summary": "Review before applying to the selected virtual database.",
  "outputKind": "virtualDatabaseProposal",
  "status": "pending",
  "payload": {
    "proposalKind": "virtualDatabaseUpdate",
    "reviewSurfaceBindingId": "virtualDatabase.form",
    "changes": [
      {
        "op": "add",
        "path": "/schemas/CLAIMS/sqlObjects/CLAIMS_MEMBER_SUMMARY",
        "summary": "Create SQL view for member-level claim totals."
      }
    ]
  }
}
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-051-001: The generated target paths for `handoffs` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-051-002: Local schemas/API/command manifests and valid/invalid fixtures for `handoffs` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-051-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/handoffs.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/handoffs --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-051`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/handoffs` | [[ApplicationShell/LeumitDB/04-contracts/handoffs]]; source spec [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/requirements]] | requirements input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/schemas/handoff-manifest.schema.json]] | schema input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/schemas/handoff-proposal.schema.json]] | schema input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/schemas/handoff-request.schema.json]] | schema input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/schemas/handoff-result.schema.json]] | schema input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/examples/invalid-handoff-settings-selection.json]] | fixture/example input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/examples/valid-handoff-manifest.json]] | fixture/example input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/examples/valid-handoff-proposal.json]] | fixture/example input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/examples/valid-handoff-request.json]] | fixture/example input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/examples/valid-handoff-result-previewed.json]] | fixture/example input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/tests/contract-cases.yaml]] | contract test input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/tests/contract-tests]] | contract test input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/tests/executable-checks]] | contract test input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs/tests/gap-closure-tests]] | contract test input for `LeumitDB/handoffs` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-051-001 | N/A | Direct dependency `LeumitDB/handoffs` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec]] | [[ApplicationShell/LeumitDB/04-contracts/handoffs]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
