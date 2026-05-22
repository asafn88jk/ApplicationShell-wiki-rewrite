---
id: semantic-command-runtime
status: draft
kind: backend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md
testingDeps:
  - backend command runtime implemented
  - frontend command service implemented
---

# Command Runtime

Backend-changing actions go through command runtime.

The command runtime is used by explorer commands, editor toolbar commands, context menu commands, and surface-emitted apply operations.

## Request

```ts
type CommandRequest = {
  commandId: string
  activityId: string
  primarySelection?: PrimarySelection
  secondarySelection?: SecondarySelection
  payload?: unknown
  preview?: boolean
  requestId: string
}
```

## Runtime steps

```text
receive request
  -> resolve command declaration
  -> check request shape
  -> check primary/secondary selection
  -> validate payload
  -> run preview or apply handler
  -> return CommandResult
```

## Command result

```ts
type CommandResult = {
  status: 'previewed' | 'applied' | 'rejected'
  message?: string
  issues?: ValidationIssue[]
  changed?: ChangedTarget[]
  focus?: SurfaceTarget
  refresh?: RefreshHint[]
  toast?: string
  operationOverlay?: OperationOverlayRequest
}
```

## Surface integration

Surfaces do not mutate saved data directly.

A surface can:

- emit a typed `SurfaceChange`
- request command preview
- request command apply
- update local draft state after a successful result
- refresh its model after a successful result

## Backend validation

Validation runs before apply. Preview uses the same validation path and returns issues without saving.


## Blocking operation overlay

A command handler may request an operation overlay for long-running or conflict-sensitive work.

The runtime opens [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|OperationDialog]] through OverlayHost, streams progress/log events, blocks conflicting UI interaction while running, and returns the final CommandResult.

See [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract|Operation Overlay Contract]].

## Purpose

Define backend behavior for Command Runtime.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]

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
Task row: `IRT-263`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.command.runtime.open` | ActivityBar/Explorer/menu selection | `CommandRuntimeContribution.open` | `local shell selection` | `none` | `CommandRuntimeViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.command.runtime.refresh` | Refresh button or initial load | `CommandRuntimeApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `CommandRuntimeView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.command.runtime.validate` | Field blur, form submit, or explicit validate command | `CommandRuntimeApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `CommandRuntimeCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.command.runtime.apply` | Primary action / Apply / Save / Compile | `CommandRuntimeApi.apply` | `POST SemanticShell command runtime service` | `CommandRuntimeCommandInput` | `CommandRuntimeCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.command.runtime.cancel` | Cancel button or Escape | `CommandRuntimeDialog.cancel` | `local UI-only` | `none` | `CommandRuntimeViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/06-backend/command-runtime.md` plus row `IRT-263` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-263`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/command-validation-contract` | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/operation-overlay-contract` | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/requirements]] | requirements input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-request.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/command-result.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/schemas/validation-issue.schema.json]] | schema input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/commands/command-kinds.yaml]] | command catalog input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-request.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/invalid-command-result.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-request.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/examples/valid-command-result.json]] | fixture/example input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/contract-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/tests/traceability-tests]] | contract test input for `SemanticShell/command-validation-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` plus 1 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/requirements]] | requirements input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-dialog-action.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-log-entry.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-event.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-request.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-overlay-state.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/schemas/operation-progress.schema.json]] | schema input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/events/operation-overlay-events.yaml]] | event catalog input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/invalid-operation-overlay-event.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/invalid-operation-overlay-request.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/valid-operation-overlay-event.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/examples/valid-operation-overlay-request.json]] | fixture/example input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/contract-tests]] | contract test input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/tests/traceability-tests]] | contract test input for `SemanticShell/operation-overlay-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-263-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-kinds.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/command-result.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/command-validation-contract/validation-issue.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-007 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-008 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-263-009 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Contract Bundle Resources

The reconciled command runtime bundle lives beside this note:

- [[ApplicationShell/SemanticShell/06-backend/command-runtime/spec|Command Runtime Spec]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/requirements|Requirements]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/tests|Tests]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/examples/command-result-applied.json|Applied Command Result Example]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/examples/command-result-rejected.json|Rejected Command Result Example]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/examples/command-result-previewed.json|Previewed Command Result Example]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/examples/command-result-applied-with-snapshot.json|Applied With Snapshot Result Example]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/examples/operation-started-result.json|Operation Started Result Example]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/examples/operation-vs-job-decision-table|Operation Vs Async Job Decision Table]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/resources/status-diagnostics-operations-pattern|Status Diagnostics And Operations Pattern]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/templates/command-handler.java|Command Handler Template]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/diagrams/command-flow|Command Flow Diagram]]
- [[ApplicationShell/SemanticShell/06-backend/command-runtime/open-questions|Open Questions]]
