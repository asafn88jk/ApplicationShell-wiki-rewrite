---
id: leumitdb-event-bus-usage
status: draft
kind: architecture
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/event-bus.md
  - ApplicationShell/SemanticShell/04-contracts/event-bus-contract.md
  - ApplicationShell/LeumitDB/03-architecture/state-management.md
testingDeps:
  - SemanticShell event bus implemented
  - LeumitDB frontend running
---

# Event Bus Usage

## Purpose

Define LeumitDB use of the SemanticShell event bus.

See [[ApplicationShell/SemanticShell/03-architecture/event-bus|SemanticShell event-bus]].

## Product event names

LeumitDB product events use the `leumitdb.` prefix.

```ts
type LeumitDbEventMap = {
  'leumitdb.connection.active.changed': {
    connectionProfileName: string | null
  }
  'leumitdb.metadata.import.started': {
    metadataSetId: string
    operationId: string
  }
  'leumitdb.metadata.refresh.started': {
    metadataSetId: string
    operationId: string
  }
  'leumitdb.virtualDatabase.published': {
    virtualDatabaseId: string
  }
}
```

## Uses

- notify Metadata Catalog activity that active runtime connection changed;
- update enabled state for import/refresh commands;
- route operation progress/log events to OperationDialog;
- request Panel focus after validation/compile/publish;
- request toast for simple terminal success.

## Rules

- Events do not carry connection passwords.
- Events do not carry full metadata object bodies.
- Events do not replace query invalidation.
- Saved data changes still go through backend commands/APIs.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- [[ApplicationShell/SemanticShell/03-architecture/event-bus]]
- [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]]
- [[ApplicationShell/LeumitDB/03-architecture/state-management]]

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-027`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-027-001: Event Bus Usage has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-027-002: Missing items `IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-027-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-027-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/03-architecture/event-bus-usage.md` plus row `IRT-027` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-027`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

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
| GF-IRT-027-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/event-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-027-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-027-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event-map.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-027-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/event-bus-contract/shell-event.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
