---
id: component-operation-dialog
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md
  - ApplicationShell/SemanticShell/05-frontend/resources/operation-dialog/jetv3-operation-dialog.md
  - ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog.md
testingDeps:
  - AppShell renders in browser
  - OverlayHost implemented
---

# OperationDialog

`OperationDialog` is a blocking overlay for a running command or surface operation.

It is hosted by [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host|OverlayHost]] and follows [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract|Operation Overlay Contract]].

The donor implementation and alert-dialog primitive are curated locally:

- [[ApplicationShell/SemanticShell/05-frontend/resources/operation-dialog/jetv3-operation-dialog]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog]]

Typical blocking operation use cases:

- connection test/connect/disconnect with runtime output;
- long-running refresh/import-style work with progress and event log.

## Implementation

OperationDialog is implemented with the shell wrapper around an alert-dialog primitive.

Allowed elements inside the dialog:

- title;
- optional description;
- progress bar with optional label;
- self-scrolling output pane for operation log lines;
- terminal error message area;
- action buttons declared by the operation contract;
- Close button when the close policy allows it.

No contribution supplies freestyle React for this dialog. Contributions request dialog behavior through operation overlay schema and stream operation events.

## Purpose

Use OperationDialog when the user must not continue editing the same work context while the operation is running.

Examples:

- testing or connecting a runtime profile;
- importing metadata;
- refreshing metadata;
- applying an operation that changes the currently loaded editor model.

## Model

```ts
type OperationDialogModel = {
  open: boolean
  operationId?: string
  title: string
  description?: string
  running: boolean
  progress?: {
    value?: number | null
    max?: number
    label?: string
  }
  logs: OperationLogEntry[]
  errorMessage?: string | null
  closePolicy: 'blocked-while-running' | 'allow-background'
  actions?: OperationDialogAction[]
  successAutoClose?: {
    delayMs: number
  }
}

type OperationDialogAction = {
  id: string
  label: string
  variant?: 'default' | 'secondary' | 'destructive' | 'outline'
  enabledWhen?: 'running' | 'succeeded' | 'failed' | 'terminal'
  commandId?: string
}

type OperationLogEntry = {
  id: string
  timestamp?: string
  message: string
  level?: 'info' | 'success' | 'error'
}
```

## Behavior

```text
command starts
  -> OverlayHost opens OperationDialog
  -> command disables conflicting UI actions
  -> progress/log events append while running
  -> output pane auto-scrolls
  -> user cannot close dialog if closePolicy is blocked-while-running
  -> terminal success or failure enables terminal actions
  -> command result refreshes relevant surface models
```

## Running state

While `running = true`:

- background shell interaction is blocked by the overlay;
- Close is disabled for `blocked-while-running` operations;
- progress is shown when available;
- log area auto-scrolls to latest event;
- command buttons that would conflict remain disabled.

## Terminal state

When the operation finishes:

- success shows completed progress and success log line;
- failure shows error message and error log line;
- Close becomes enabled;
- operation may auto-close on success when `successAutoClose.delayMs` is set by the contribution;
- the command result may request surface refresh, Panel focus, or toast.

## Panel relationship

OperationDialog is for blocking, in-progress interaction.

Panel is for persistent output, diagnostics, logs, and results after or outside the blocking operation.

A completed OperationDialog may copy or link its result/logs into Panel when the result should remain visible.

## Rules

- Use OperationDialog only for operations that must block conflicting interaction.
- Do not use OperationDialog for passive background status.
- Do not use OperationDialog as a primary editor.
- Do not hide errors only in toast; terminal failure stays visible in the dialog until closed.
- Logs are diagnostic text, not secrets. Passwords must never be logged.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- [[ApplicationShell/SemanticShell/05-frontend/shell-components]]
- [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]
- [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Backend/validation failures remain visible in the owning surface, Panel, or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]
Task row: `IRT-240`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-01 — Identity and bounded scope | satisfied | See `IR-01` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |
| IR-15 — Evidence chain | satisfied | See `IR-15` subsection below or the explicit packet evidence path. |
| mandatory review | satisfied | Reviewed against IR-SPEC-01 through IR-SPEC-15; unsupported readiness claims are not introduced. |

### IR-SPEC-01 identity and bounded scope

- Frontmatter identity is retained.
- Bounded scope is this note plus the packet task row above.
- In scope: close the listed IR-SPEC gaps for this note.
- Out of scope: product implementation code, broad product readiness claims, and unmanifested edits.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-240-001: OperationDialog has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-240-002: Missing items `IR-01, IR-11, IR-12, IR-15` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-240-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-240-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md` plus row `IRT-240` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

## Required generated files manifest — 2026-05-20

Task row: `IRT-240`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `SemanticShell/theme-contract` | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `SemanticShell/operation-overlay-contract` | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]; source spec [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]]; manifest [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/requirements]] | requirements input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/surface-theme-context.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/schemas/theme-state.schema.json]] | schema input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.invalid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/examples/theme-state.valid.json]] | fixture/example input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/contract-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/executable-checks]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/gap-closure-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract/tests/traceability-tests]] | contract test input for `SemanticShell/theme-contract` | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts`, `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| GF-IRT-240-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-240-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-240-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-240-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-240-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-240-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `OperationDialog`.
- Purpose: blocking overlay for a running command or surface operation that must prevent conflicting UI interaction.
- Owner: `SemanticShell`.
- Boundary: implemented through `OverlayHost` and operation overlay contract; not a primary editor, passive status area, or arbitrary contribution UI container.

### Reachability and shell placement

- Opened by `OverlayHost` when a command or surface operation requests an overlay of kind `operation`.
- Floats above all shell regions and blocks background interaction while modal.
- Used for operations such as connection setup or metadata refresh/import only when continued editing would be unsafe or confusing.

### Wireframe

```text
┌──────────── OperationDialog ────────────┐
│ Title                                    │
│ Optional description                     │
│ Progress label       [██████      ]      │
│ ┌─ operation log ─────────────────────┐ │
│ │ timestamp info message              │ │
│ │ timestamp success/error message     │ │
│ └─────────────────────────────────────┘ │
│ Error message if terminal failure        │
│                  [Action] [Close]        │
└──────────────────────────────────────────┘
```

### Visual anatomy

- Alert-dialog shell wrapper with title, optional description, progress region, log output pane, terminal error area, and declared action buttons.
- Progress bar may be determinate or indeterminate when `value` is null/absent.
- Log pane is self-scrolling and auto-scrolls while running.
- Close is disabled while running when `closePolicy = 'blocked-while-running'`.
- Terminal success/failure changes available actions and keeps failure visible until close.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `operation-dialog.root` | Operation dialog | Modal dialog | N/A | OverlayHost modal layer | Presents blocking operation state and traps focus. | `OperationDialogModel.open` is true. | Hidden when no operation overlay is active. | Operation overlay model from `OverlayHost`. | `Tab` cycles inside dialog; `Escape` follows close policy. | `role="alertdialog"` or `role="dialog"` with `aria-modal="true"`; `data-testid="operation-dialog.root"` |
| `operation-dialog.progress` | Progress label | Progress bar | N/A | Dialog body | Shows determinate or indeterminate progress. | `progress` exists or operation is running. | Hidden when operation has no progress to show and contract allows omission. | Operation progress events. | N/A not focusable. | `role="progressbar"` when progress is shown; `aria-valuenow` when determinate; `data-testid="operation-dialog.progress"` |
| `operation-dialog.log` | Operation log | Scrollable log list | N/A | Dialog body | Appends operation events and auto-scrolls while running. | `logs` array exists. | Empty log pane may show no entries when operation has not emitted logs. | Operation log events. | Focusable region only when keyboard scrolling is needed. | `role="log"`; `aria-live="polite"`; `data-testid="operation-dialog.log"` |
| `operation-dialog.error` | Error message | Alert | N/A | Terminal error area | Shows terminal failure message until user closes. | `errorMessage` exists. | Hidden when no terminal failure exists. | Operation terminal failure event. | Focus moves to error summary on terminal failure when appropriate. | `role="alert"`; `data-testid="operation-dialog.error"` |
| `operation-dialog.action` | Declared action label | Button | Optional action icon if shell primitive supports it | Dialog footer | Runs declared terminal/running action command. | Action `enabledWhen` matches operation state and command is enabled. | Disabled when operation state does not match, command is pending, or validation forbids it. | `commandRegistry.execute(action.commandId)` or local operation action. | `Enter`/`Space` activates. | `data-testid="operation-dialog.action.<actionId>"`; disabled state exposed. |
| `operation-dialog.close` | Close | Button | Optional close icon | Dialog footer | Closes dialog and returns focus to operation opener. | Operation is terminal, or `closePolicy = 'allow-background'`. | Disabled while running when `closePolicy = 'blocked-while-running'`. | `shell.overlay.close(operationId)`. | `Enter`/`Space` activates; `Escape` activates only when close policy allows. | `aria-label="Close operation dialog"`; `data-testid="operation-dialog.close"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `operation-dialog.log` | Log entry row | Operation message | Severity marker from `level` | `OperationLogEntry` | Timestamp, level, and message text | Append order; no user sorting/filtering | No row selection; scroll only | Empty log area before first operation log event |


### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `operation-dialog` | `OverlayHost` operation overlay request | `OperationDialogModel.title` | Progress, log, error, declared actions, close | Dialog title or first enabled safe action | Close policy blocks running close when required; terminal close returns focus | Operation overlay contract and `shell.overlay.close` |


### State ownership

- Owns local scroll position, focus management inside dialog, and rendering of operation model.
- Reads operation model, progress events, log events, terminal state, close policy, action declarations, and blocking overlay state from `OverlayHost`/operation overlay contract.
- Writes close requests and declared action command requests.
- Does not own operation execution or backend persistence; command runtime owns operation behavior.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `shell.overlay.open(operation)` | Command starts blocking operation | `OperationDialogModel` seed with operation id/title/policy. | `OverlayHost`. | Dialog opens and background interaction is blocked. | Overlay error UI; operation should not continue without visible state. |
| `operationOverlay.event(progress)` | Operation progress event | Operation id and progress patch. | Operation overlay reducer. | Progress bar updates. | Invalid/stale event ignored with diagnostic. |
| `operationOverlay.event(log)` | Operation log event | `OperationLogEntry`. | Operation overlay reducer. | Log row appended and auto-scrolled. | Invalid log entry omitted; no secrets rendered. |
| `operationOverlay.event(terminal)` | Operation completes/fails | Terminal status, result, optional error. | Operation overlay reducer and command runtime result handler. | Actions update; surface/panel/toast refresh requests run as declared. | Error remains visible in dialog until closed. |
| `shell.overlay.close(operationId)` | Close button or allowed `Escape` | Operation id. | `OverlayHost`. | Dialog closes and focus returns to opener. | Close denied while blocked-running; disabled reason remains visible. |
| `commandRegistry.execute(action.commandId)` | Declared action button | Action id and operation context. | Command runtime. | Declared follow-up action executes. | Failure shown in dialog or Panel according to command result. |

### Validation and security

- Operation model must conform to [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]].
- Close policy must be enforced for pointer, keyboard, and programmatic close attempts.
- Logs are diagnostic text; passwords, tokens, connection strings, and other secrets must never be logged.
- Action command ids must be declared and validated before enabling buttons.
- Terminal failures must not be hidden only in toast.

### Accessibility

- Modal dialog uses labelled title and optional description.
- While open, focus is trapped inside the dialog and background regions are inert.
- Progress exposes `role="progressbar"` with determinate values when known.
- Log output uses a polite live region; terminal error uses alert semantics.
- Disabled close state must communicate why closing is blocked.

### Design tokens and styling

- Use overlay scrim, dialog surface, elevation, border, title typography, progress, log surface, success/error, destructive/default button, disabled, and focus-ring tokens.
- Do not introduce operation-specific colors outside theme semantic status tokens.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]], [[ApplicationShell/SemanticShell/04-contracts/theme-contract]], [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]], [[ApplicationShell/SemanticShell/05-frontend/resources/operation-dialog/jetv3-operation-dialog]], and [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog]].
- Generated files: no OperationDialog-specific generated file is declared here. Operation overlay and theme generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] Blocking operation opens a modal dialog and blocks conflicting background interaction.
- [ ] Progress, logs, terminal success, terminal failure, close policy, and declared actions render according to the operation model.
- [ ] Running close is disabled when policy requires and cannot be bypassed by `Escape` or backdrop behavior.
- [ ] Terminal failure remains visible until the user closes the dialog.
- [ ] Logs never display secrets and remain self-scrolling while running.

### Verification steps

1. Open OperationDialog for running, determinate, indeterminate, success, failure, and auto-close scenarios.
2. Verify close policy by pointer, keyboard, backdrop, and programmatic close attempts.
3. Verify progressbar, live log, terminal error, and action button accessibility semantics.
4. Verify command runtime result refreshes relevant surfaces/Panel/toast as declared.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].
