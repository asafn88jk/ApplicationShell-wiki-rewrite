---
id: graph-surface-contract
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md
  - ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md
testingDeps:
  - React Flow graph host implemented
  - graph projection loader implemented
---

# Graph Surface Contract

Defines graph projection, graph session, and graph change envelopes for the shell-owned graph host.

## Contract pack

- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec|Pack spec]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests|Contract tests]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files|Codegen targets]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/open-gaps|Open gaps]]

## Schemas

- `graph-instance.schema.json`
- `graph-session-state.schema.json`
- `graph-surface-change.schema.json`
- `schemas/graph-surface-envelope.schema.json`

## Examples

- `graph-surface.valid.json`
- `graph-surface.invalid.json`

## Rules retained from the prose contract

- SemanticShell stays product-neutral.
- Shell-owned hosts and registries remain the only owners of shell regions, shared primitives, selection routing, and command dispatch.
- Contributions declare metadata, command identifiers, validation mappings, data projections, and narrow adapter seams.
- Contract payloads are validated at the boundary before runtime registration or apply flows.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-217`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md` plus row `IRT-217` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-217`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/graph-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/requirements]] | requirements input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-instance.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-session-state.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-change.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/schemas/graph-surface-envelope.schema.json]] | schema input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.invalid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/examples/graph-surface.valid.json]] | fixture/example input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/traceability-tests]] | contract test input for `SemanticShell/graph-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-217-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/graph-surface-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-217-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/graph-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Greenfield implementation slice — 2026-05-20

The first implementation slice keeps Graphtool as donor evidence only and implements the SemanticShell-owned graph seam in frontend code.

Implemented scope:

- shell-owned `GraphSurfaceModel` metadata and projection shape;
- secondary selections for graph nodes, areas, handles, and edges;
- declared graph commands and disabled reasons;
- declared gesture mappings;
- graph-specific style-boundary checks.

Out of scope for this slice:

- direct donor module imports;
- direct React Flow dependency adoption;
- generated contract output consumption before committed generator artifacts exist.

See [[ApplicationShell/SemanticShell/05-frontend/graph-surface-host]], [[ApplicationShell/SemanticShell/04-contracts/graph-command-contract]], [[ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract]], and [[ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates]].
