---
id: semantic-shell-code-editor-surface-contract-pack
status: draft
kind: contract
owner: SemanticShell
sourceNote: ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md
contractKind:
  - schema
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-state-view-core.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-language-support.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-autocomplete.md
  - ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-lint.md
testingDeps: []
---

# Code Editor Surface Contract Pack

This pack defines the reusable CodeMirror editor binding used by SQL, Java, and future code-like surfaces.

## Artifacts

- Requirements: [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/requirements.md]]
- Schema: [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]]
- Valid example: [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/valid-sql-code-editor-binding.json]]
- Invalid example: [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/invalid-product-owned-host.json]]
- Tests: [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests.md]]

## Rules

- `surfaceKind` is `code`.
- `hostOwner` is always `shell`.
- `languageId` selects a shell-registered language extension.
- Completion and issue providers are contribution-owned by id.
- Command ids are declared by the contribution and dispatched through the shell command runtime.
- Code range selection is emitted as secondary selection.

## Contract Hardening Checklist

- Owner: SemanticShell.
- Boundary: `code-editor-surface-contract` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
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

- Code editor surface contracts reuse the shared editor startup validation order.
- Language extensions are contributed by products while the CodeMirror host remains a shell surface.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-208`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-08 — Exact implementation file manifest | satisfied | See `IR-08` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-08 exact implementation file manifest

| FM ID | Path | Action | Owner | Purpose | Coupled files/tests | Verification |
|---|---|---|---|---|---|---|
| `FM-IRT-208-SPEC` | `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md` | modify | ApplicationShell | Persist this remediation section and remove unsupported readiness ambiguity. | [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]] progress, verification, code review, telemetry | `git diff --check -- ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md` |
| `FM-IRT-208-PACKET` | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` | modify | ApplicationShell | Record row completion evidence. | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md`, `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` | `grep -n "IRT-208" ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` |

Product implementation files are not authorized by this spec-remediation packet. A successor product implementation packet must list exact implementation-repo source, test, generated, and migration files before code changes begin.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-208-001: Code Editor Surface Contract Pack has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-208-002: Missing items `IR-08, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-208-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-208-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md` plus row `IRT-208` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-208`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/code-editor-surface-contract` | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/requirements]] | requirements input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/schemas/code-editor-binding.schema.json]] | schema input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/invalid-product-owned-host.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/examples/valid-sql-code-editor-binding.json]] | fixture/example input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/contract-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/executable-checks]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/code-editor-surface-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-208-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/binding-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-208-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/code-editor-surface-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
