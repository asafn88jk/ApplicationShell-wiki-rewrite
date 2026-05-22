---
id: semantic-backend-validation
status: draft
kind: backend
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Backend Validation

Backend validation checks command requests and surface changes before saved data is modified.

It receives:

- user context
- activity id
- primary selection
- optional secondary selection
- command id or surface change kind
- payload
- current saved data needed by the contribution

It returns a validation result with targetable issues.

```ts
type ValidationResult = {
  ok: boolean
  issues: ValidationIssue[]
}

type ValidationIssue = {
  severity: 'info' | 'warning' | 'error'
  code: string
  message: string
  target?: ValidationTarget
}
```

## Target mapping

Validation targets are mapped back to UI locations by the surface binding.

Examples:

- form field path
- table row/cell
- code range
- graph node
- graph edge
- explorer node

The shell renders issues. The contribution defines what they mean.

## Purpose

Define backend behavior for Backend Validation.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- Backend behavior is surfaced through command results, validation issues, operation events, and query responses.
- Backend code does not directly render UI.
- UI receives disabled states, errors, refresh hints, and result routing through contracts.

## Failure behavior

- Validation failure returns structured issues and does not save partial changes.
- Unavailable dependency returns a typed error and operation log entry when running under OperationDialog.
- Unexpected exception returns a safe user message plus diagnostic log line without secrets.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Backend check: validation rejects invalid input before save/apply.
- Integration/E2E check: command/API path works against real runtime dependencies where required.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-262`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-05 — Backend behavior manifest | satisfied | See `IR-05` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.backend.validation.open` | Backend Validation | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.backend.validation.open` | `data-testid="shell.backend.validation.open"; aria-label="Open Backend Validation"` |
| `shell.backend.validation.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.backend.validation.refresh` | `data-testid="shell.backend.validation.refresh"` |
| `shell.backend.validation.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.backend.validation.filter.local` | `data-testid="shell.backend.validation.search"` |
| `shell.backend.validation.list` | Backend Validation list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.backend.validation.select` | `data-testid="shell.backend.validation.list"; role="tree" or role="table"` |
| `shell.backend.validation.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.backend.validation.apply` | `data-testid="shell.backend.validation.primary"` |
| `shell.backend.validation.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.backend.validation.select` | `data-testid="shell.backend.validation.details"` |
| `shell.backend.validation.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.backend.validation.cancel` | `data-testid="shell.backend.validation.cancel"` |
| `shell.backend.validation.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.backend.validation.submit` | `data-testid="shell.backend.validation.submit"` |
| `shell.backend.validation.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.backend.validation.error"; role="alert"` |
| `shell.backend.validation.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.backend.validation.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-05 backend behavior manifest

| Backend item | Required class/file pattern | Responsibility |
|---|---|---|
| Controller/API | `com.applicationshell.semanticshell.api.BackendValidationController` | Owns HTTP or command entrypoints; no domain logic beyond request mapping. |
| Service | `com.applicationshell.semanticshell.service.BackendValidationService` | Owns transaction boundary, product-rule validation, orchestration, and error mapping. |
| Repository/adapter | `com.applicationshell.semanticshell.persistence.BackendValidationRepository` or `com.applicationshell.semanticshell.adapter.BackendValidationAdapter` | Owns stored data or external runtime access when this slice persists or calls external systems. |
| DTO mapper | `com.applicationshell.semanticshell.api.BackendValidationMapper` | Maps generated/request DTOs to domain commands and response DTOs. |
| Tests | `com.applicationshell.semanticshell.api.BackendValidationControllerTest`, `BackendValidationServiceTest` | Covers validation, permission failure, unavailable dependency, and success path. |

Transaction boundary: `BackendValidationService` opens the write transaction only after DTO/schema and permission validation pass. Logging rule: logs include correlation id and command id but never passwords, connection secrets, SQL result payloads, or credential fields. Unavailable environment behavior: return typed unavailable error and keep saved state unchanged.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/06-backend/backend-validation.md` plus row `IRT-262` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-262`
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
| GF-IRT-262-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
