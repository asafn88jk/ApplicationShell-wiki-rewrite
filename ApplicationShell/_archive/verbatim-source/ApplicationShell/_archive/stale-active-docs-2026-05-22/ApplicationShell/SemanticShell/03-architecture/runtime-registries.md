---
id: semantic-runtime-registries
status: draft
kind: architecture
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model.md
  - ApplicationShell/SemanticShell/03-architecture/state-management.md
  - ApplicationShell/SemanticShell/03-architecture/event-bus.md
testingDeps:
  - runtime provider implemented
  - registries reject duplicate ids
---

# Runtime Registries

## Purpose

Define shell runtime registries and services.

## Registries

| Registry | Holds | Key |
|---|---|---|
| ActivityRegistry | activity contributions | activity id |
| NodeClassRegistry | explorer node classes | node kind |
| EditorSurfaceRegistry | surface bindings | binding id |
| SurfaceHostRegistry | generic surface hosts | surface kind |
| CommandRegistry | commands | command id |
| ValidationRegistry | validators and target mappers | validator id |
| RenderAdapterRegistry | narrow render adapters | adapter id |

## Runtime services

| Service | Role |
|---|---|
| CommandService | checks command visibility/enabled state and executes commands |
| SelectionService | owns primary and secondary selection changes |
| SurfaceService | resolves selected node to surface binding and host |
| OverlayService | opens settings, confirmations, command payload forms, and operation dialogs |
| PanelService | focuses panel tabs and publishes panel result models |
| EventBus | sends typed shell notices |

## Provider flow

```mermaid
flowchart TD
  Provider[WorkbenchRuntimeProvider]
  Contributions[Contributions]
  Registries[Registries]
  Services[Services]
  Context[WorkbenchContext]
  Shell[Shell UI]

  Provider --> Registries
  Provider --> Services
  Contributions --> Registries
  Registries --> Context
  Services --> Context
  Context --> Shell
```

## Rules

- Registries reject duplicate ids.
- Services read registries, not feature modules.
- Shell UI reads runtime context.
- Product code registers into runtime; runtime does not import product code directly.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- [[ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model]]
- [[ApplicationShell/SemanticShell/03-architecture/state-management]]
- [[ApplicationShell/SemanticShell/03-architecture/event-bus]]

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid state or unavailable dependency is rejected before saved data changes.
- Errors are surfaced through the consuming UI contract.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Architecture check: implementation keeps stated boundaries.
- Contract check: consuming specs reference this model explicitly.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-204`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-204-001: Runtime Registries has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-204-002: Missing items `IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-204-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-204-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/03-architecture/runtime-registries.md` plus row `IRT-204` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-204`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-204-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
