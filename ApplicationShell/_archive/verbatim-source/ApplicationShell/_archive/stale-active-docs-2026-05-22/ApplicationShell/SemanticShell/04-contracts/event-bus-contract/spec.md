---
id: event-bus-contract-pack-spec
status: draft
kind: contract
owner: SemanticShell
contractKind:
  - schema
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/event-bus.md
  - ApplicationShell/SemanticShell/04-contracts/state-management-contract.md
testingDeps: []
---

# Event Bus Contract Pack

## Purpose

Defines the typed frontend event bus envelope, known SemanticShell event types, and product-neutral event payload schemas.

## Owner

SemanticShell owns this contract pack. It is product-neutral and must not include product-specific backend, adapter, or domain details.

## Scope

Methodology artifacts:

- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/requirements.md]]

In scope:

- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/schemas/shell-event-envelope.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/schemas/shell-event.schema.json]]

Supporting catalogs:

- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/events/event-types.yaml]]

Examples:

- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/examples/valid-shell-event.json]]
- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/examples/invalid-shell-event.json]]

Out of scope decisions are recorded in [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/open-gaps|open-gaps]].

## Contract rules

- Required properties and enum values in the schemas are boundary validation requirements.
- Fields documented as product-neutral extension payloads remain intentionally unconstrained by this pack.
- Runtime implementations must not infer success from partial data; they must return or emit the declared result/event model.

## Checks

Contract test expectations are listed in [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/tests/contract-tests|contract-tests]].

Requirement traceability is listed in [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/tests/traceability-tests.md|traceability-tests]].

The generated target file list is in [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files|target-files]].

## Contract Hardening Checklist

- Owner: SemanticShell.
- Boundary: `event-bus-contract` is a `- schema` contract pack consumed through this folder, not by hidden assumptions.
- Inputs: request payloads, examples, schemas, commands, API files, or persistence files present in this pack.
- Outputs: validated contract artifacts, generated target declarations, and implementation-facing test cases.
- Validation rules: local validators must pass for pack structure, methodology, artifact syntax, examples, and references.
- Failure mapping: invalid examples and rejected commands/API requests must produce typed validation failures in the consuming implementation.
- Version rule: schema/API changes that break examples or generated targets require a contract-pack update in the same change.
- Artifact map:
  - `codegen`
  - `events`
  - `examples`
  - `open-gaps.md`
  - `requirements.md`
  - `schemas`
  - `tests`
- Cold-ready status: blocked by 3 open gap item(s) until the owning artifacts and tests are updated.
- Executable check status: present.

## Gap Closure Decisions — 2026-05-19

- Event timestamps are ISO 8601 date-time strings produced by the emitting runtime clock.
- The event bus preserves publish order inside one frontend runtime; cross-runtime ordering is not guaranteed.
- Product events must use a product-prefixed type and register their schema before contribution startup completes.

## Gap Closure Checks

- `open-gaps.md` has no active bullet entries.
- `tests/executable-checks.md` runs the local contract validators for this pack.
- Requirement and test notes reference the artifacts named by this spec.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]
Task row: `IRT-214`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-08 — Exact implementation file manifest | satisfied | See `IR-08` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.spec.open` | ActivityBar/Explorer/menu selection | `SpecContribution.open` | `local shell selection` | `none` | `SpecViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.spec.refresh` | Refresh button or initial load | `SpecApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `SpecView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.spec.validate` | Field blur, form submit, or explicit validate command | `SpecApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `SpecCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.spec.apply` | Primary action / Apply / Save / Compile | `SpecApi.apply` | `POST SemanticShell command runtime service` | `SpecCommandInput` | `SpecCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.spec.cancel` | Cancel button or Escape | `SpecDialog.cancel` | `local UI-only` | `none` | `SpecViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-08 exact implementation file manifest

| FM ID | Path | Action | Owner | Purpose | Coupled files/tests | Verification |
|---|---|---|---|---|---|---|
| `FM-IRT-214-SPEC` | `ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md` | modify | ApplicationShell | Persist this remediation section and remove unsupported readiness ambiguity. | [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]] progress, verification, code review, telemetry | `git diff --check -- ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md` |
| `FM-IRT-214-PACKET` | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` | modify | ApplicationShell | Record row completion evidence. | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md`, `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` | `grep -n "IRT-214" ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/progress.md` |

Product implementation files are not authorized by this spec-remediation packet. A successor product implementation packet must list exact implementation-repo source, test, generated, and migration files before code changes begin.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-214-001: Event Bus Contract Pack has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-214-002: Missing items `IR-04, IR-08, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-214-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-214-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md` plus row `IRT-214` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-214`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-006-semanticshell-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/event-bus-contract` | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/requirements]] | requirements input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/schemas/shell-event-envelope.schema.json]] | schema input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/schemas/shell-event.schema.json]] | schema input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/events/event-types.yaml]] | event catalog input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/examples/invalid-shell-event.json]] | fixture/example input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/examples/valid-shell-event.json]] | fixture/example input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/tests/contract-tests]] | contract test input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/tests/traceability-tests]] | contract test input for `SemanticShell/event-bus-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-214-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-214-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-214-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-214-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
