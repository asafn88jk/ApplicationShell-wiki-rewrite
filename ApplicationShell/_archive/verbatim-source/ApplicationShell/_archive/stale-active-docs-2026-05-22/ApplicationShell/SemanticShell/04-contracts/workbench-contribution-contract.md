---
id: workbench-contribution-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Workbench Contribution Contract

Defines declarative contribution manifests, registrations, and narrow render adapter declarations.

## Contract pack

- [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec|Pack spec]]
- [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/contract-tests|Contract tests]]
- [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files|Codegen targets]]
- [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/open-gaps|Open gaps]]

## Schemas

- `contribution-manifest.schema.json`

## Examples

- `contribution-manifest.valid.yaml`
- `contribution-manifest.invalid.yaml`
- `custom-renderer.valid.yaml`
- `custom-renderer.invalid.yaml`

## Rules retained from the prose contract

- SemanticShell stays product-neutral.
- Shell-owned hosts and registries remain the only owners of shell regions, shared primitives, selection routing, and command dispatch.
- Contributions declare metadata, command identifiers, validation mappings, data projections, and narrow adapter seams.
- Contract payloads are validated at the boundary before runtime registration or apply flows.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-233`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract.md` plus row `IRT-233` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-233`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/workbench-contribution-contract` | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/requirements]] | requirements input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/schemas/contribution-manifest.schema.json]] | schema input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/contribution-manifest.invalid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/contribution-manifest.valid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/custom-renderer.invalid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/examples/custom-renderer.valid.yaml]] | fixture/example input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/contract-tests]] | contract test input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/traceability-tests]] | contract test input for `SemanticShell/workbench-contribution-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-233-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/contribution-manifest-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-233-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/workbench-contribution-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
