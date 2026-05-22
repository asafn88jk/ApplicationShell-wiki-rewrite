---
id: component-overlay-host
status: draft
kind: frontend
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md
testingDeps:
  - AppShell renders in browser
  - OverlayHost implemented
---

# OverlayHost

`OverlayHost` renders modal and floating UI above the shell frame.

## Owns

- Settings Surface
- User Management Surface
- confirmations
- command payload forms
- operation dialogs
- login/session modal when product uses shell-hosted login
- blocking error dialogs
- transient popovers that must escape pane clipping

## Overlay kinds

```ts
type OverlayKind =
  | 'settings'
  | 'user-management'
  | 'confirm'
  | 'command-payload'
  | 'operation'
  | 'login'
  | 'error'
```

## Operation overlays

Blocking operation overlays use [[ApplicationShell/SemanticShell/05-frontend/components/operation-dialog|OperationDialog]].

Contract: [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract|Operation Overlay Contract]].

Use them for command-scoped work where background interaction would be unsafe or confusing, such as connection setup or metadata import/refresh.

## Rules

- Settings use OverlayHost.
- Confirm destructive actions through OverlayHost.
- Blocking command progress uses OperationDialog.
- OverlayHost is not an activity.
- OverlayHost is not an explorer node.
- Product overlays must be declared through shell overlay contracts.

## Purpose

Define the UI behavior for OverlayHost.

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
Task row: `IRT-241`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.overlay.host.open` | OverlayHost | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.overlay.host.open` | `data-testid="shell.overlay.host.open"; aria-label="Open OverlayHost"` |
| `shell.overlay.host.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.overlay.host.refresh` | `data-testid="shell.overlay.host.refresh"` |
| `shell.overlay.host.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.overlay.host.filter.local` | `data-testid="shell.overlay.host.search"` |
| `shell.overlay.host.list` | OverlayHost list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.overlay.host.select` | `data-testid="shell.overlay.host.list"; role="tree" or role="table"` |
| `shell.overlay.host.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.overlay.host.apply` | `data-testid="shell.overlay.host.primary"` |
| `shell.overlay.host.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.overlay.host.select` | `data-testid="shell.overlay.host.details"` |
| `shell.overlay.host.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.overlay.host.cancel` | `data-testid="shell.overlay.host.cancel"` |
| `shell.overlay.host.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.overlay.host.submit` | `data-testid="shell.overlay.host.submit"` |
| `shell.overlay.host.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.overlay.host.error"; role="alert"` |
| `shell.overlay.host.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.overlay.host.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.overlay.host.open` | ActivityBar/Explorer/menu selection | `OverlayHostContribution.open` | `local shell selection` | `none` | `OverlayHostViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.overlay.host.refresh` | Refresh button or initial load | `OverlayHostApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `OverlayHostView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.overlay.host.validate` | Field blur, form submit, or explicit validate command | `OverlayHostApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `OverlayHostCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.overlay.host.apply` | Primary action / Apply / Save / Compile | `OverlayHostApi.apply` | `POST SemanticShell command runtime service` | `OverlayHostCommandInput` | `OverlayHostCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.overlay.host.cancel` | Cancel button or Escape | `OverlayHostDialog.cancel` | `local UI-only` | `none` | `OverlayHostViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md` plus row `IRT-241` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-005-semanticshell-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-241`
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
| GF-IRT-241-001 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-241-002 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/theme-contract/theme-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-241-003 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-241-004 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-event.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-241-005 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-request.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-241-006 | `ApplicationShell/frontend/src/generated/contracts/semantic-shell/operation-overlay-contract/operation-overlay-state.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec]] | [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

- Component: `OverlayHost`.
- Purpose: render modal and floating UI above the shell frame.
- Owner: `SemanticShell`.
- Boundary: owns overlay stack and modality; product overlays must be declared through shell overlay contracts and cannot bypass the shell with arbitrary unmanaged modal roots.

### Reachability and shell placement

- Mounted by `AppShell` as the topmost shell layer after all primary regions.
- Receives overlay requests from ActivityBar settings, CommandBar payload forms, ContextMenuHost payload flows, EditorArea dirty prompts, OperationDialog requests, and blocking errors.
- Operation overlays delegate their body to `OperationDialog`.

### Wireframe

```text
AppShell regions
└─ OverlayHost layer
   ├─ scrim/backdrop when modal
   └─ dialog/popover surface
      ├─ title/header
      ├─ contract-defined body
      └─ footer actions
```

### Visual anatomy

- Overlay stack root above the shell frame.
- Optional scrim/backdrop for modal overlays.
- Dialog/popover surface uses theme elevation, border, and focus ring.
- Overlay kinds: `settings`, `user-management`, `confirm`, `command-payload`, `operation`, `login`, and `error`.
- Only active top modal receives focus; lower shell regions are inert when modal overlay is open.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `overlay-host.root` | Overlay host | Layer container | N/A | Above AppShell regions | Renders overlay stack and escaping popovers. | `AppShell` is mounted. | Empty when overlay stack is empty. | `shell.overlay.stack` state. | N/A container. | `data-testid="overlay-host.root"` |
| `overlay-host.backdrop` | Modal backdrop | Scrim | N/A | Behind active modal | Blocks background interaction; may close only overlays whose policy permits backdrop close. | Modal overlay is active. | Close blocked when overlay policy forbids backdrop close. | `shell.overlay.requestClose(topOverlayId)`. | `Escape` follows top overlay close policy, not backdrop element focus. | `aria-hidden="true"`; `data-testid="overlay-host.backdrop"` |
| `overlay-host.close` | Close | Button | Optional close icon | Dialog header/footer when close is allowed or visible-disabled | Requests close for active overlay and restores focus to opener. | Overlay close policy allows close. | Disabled while operation/confirm/payload policy blocks closing. | `shell.overlay.close(overlayId)`. | `Enter`/`Space`; `Escape` if allowed. | `aria-label="Close"`; `data-testid="overlay-host.close.<overlayId>"` |
| `overlay-host.cancel` | Cancel | Secondary button | N/A | Confirm/payload/login/error footer when applicable | Cancels overlay without executing destructive or submit action. | Overlay declares cancel action. | Hidden when overlay kind has no cancel action. | `shell.overlay.cancel(overlayId)`. | `Enter`/`Space`; `Escape` may invoke when policy allows. | `data-testid="overlay-host.cancel.<overlayId>"` |
| `overlay-host.confirm` | Confirm | Primary or destructive button | N/A | Confirm dialog footer | Confirms declared action and forwards to command runtime when applicable. | Confirmation is valid and command remains enabled. | Disabled when command validation fails or operation is pending. | `commandRegistry.execute(commandId, payload)` or local confirm resolver. | `Enter`/`Space`. | `data-testid="overlay-host.confirm.<overlayId>"` |
| `overlay-host.payload-form` | Command payload | Form | N/A | Command-payload overlay body | Collects declared command payload fields and validates before submit. | Payload schema is available. | Disabled/unsupported when command payload schema is invalid. | Command-validation contract and `commandRegistry.execute`. | Form tab order; `Enter` submits only when valid. | `aria-labelledby` overlay title; `data-testid="overlay-host.payload-form.<commandId>"` |
| `overlay-host.settings` | Settings | Modal dialog | Settings icon comes from opener | Settings overlay body | Shows the tabbed Settings Surface with `shell.settings.appearance` selected when opened from ActivityBar. | Settings overlay descriptor is active. | Hidden when not requested. | `shell.overlay.open({ kind: 'settings' })`. | Dialog tab order; `Escape` closes if no blocking child state. | `role="dialog"`; `aria-modal="true"`; `data-testid="overlay-host.settings"` |
| `overlay-host.operation` | Operation | Operation dialog host | N/A | Operation overlay body | Delegates rendering to `OperationDialog`. | Operation overlay descriptor is active. | Hidden when no operation overlay. | Operation overlay contract. | Delegated to `OperationDialog`. | `data-testid="overlay-host.operation"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| `overlay-host.direct-table-list-tree` | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A — OverlayHost owns overlay stack; list-like content is owned by specific overlay contracts such as OperationDialog |


N/A — `OverlayHost` does not own product tables, trees, or lists. Any list-like content inside a specific overlay is owned by that overlay contract, such as `OperationDialog` owning its log list.

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| `overlay.settings` | ActivityBar settings icon or shell settings command | Settings | Settings tabs including Appearance and registered client tabs | Active tab trigger or first invalid/first control in selected settings tab | Close/cancel returns focus to opener | `shell.overlay.open(settings)` |
| `overlay.confirm` | Confirmation-required command | Confirmation title | Confirm and cancel | Cancel or least destructive action | Confirm forwards action; cancel closes without mutation | `shell.overlay.confirm` |
| `overlay.command-payload` | Payload-required command | Command payload label | Payload fields, validation summary, submit, cancel | First invalid field or first field | Submit executes; cancel returns focus | `commandValidation.validatePayload` and `commandRegistry.execute` |
| `overlay.operation` | Blocking operation request | Operation title | Progress, logs, errors, actions | Delegated by OperationDialog | Operation close policy controls close | Operation overlay contract |
| `overlay.login` | Product shell-hosted login/session flow | Login/session label | Declared session fields/actions | First session field/action | Product/session policy controls close | Product/session shell contribution |
| `overlay.error` | Blocking shell/runtime error | Error title | Error summary and acknowledgement/action controls | Primary safe action | Closes after acknowledgement when required | `shell.overlay.close` |
| `overlay.escaping-popover` | Shell control needing clipping escape | Popover label | Contract-defined compact content | First interactive popover control | Outside click, `Escape`, source removal, or explicit close | `shell.overlay.open(popover)` |


### State ownership

- Owns overlay stack order, modality, focus trap, opener focus return, backdrop policy, and top-overlay keyboard handling.
- Reads overlay descriptors from shell store and child overlay contracts.
- Writes close, cancel, confirm, submit, and stack update actions.
- Does not own product data or command behavior; it forwards actions to command runtime or typed overlay handlers.

### Command/API map

| Command/API | Trigger | Request payload | Handler boundary | Success result | Failure result |
|---|---|---|---|---|---|
| `shell.overlay.open` | Child component or command request | Overlay descriptor with kind/id/opener/policy. | OverlayHost stack reducer. | Overlay renders above shell and focus moves inside. | Invalid descriptor rejected with shell error. |
| `shell.overlay.close` | Close button, allowed `Escape`, or allowed backdrop | Overlay id. | OverlayHost stack reducer. | Overlay removed and focus returns to opener. | Close denied with disabled reason when policy blocks. |
| `shell.overlay.cancel` | Cancel action | Overlay id and optional cancel reason. | OverlayHost stack reducer or overlay-specific handler. | Overlay closes without command mutation. | Cancellation blocked if overlay policy forbids. |
| `shell.overlay.confirm` | Confirm action | Overlay id and declared command/payload. | Command runtime or typed handler. | Confirmed action runs; overlay closes or updates according to result. | Validation/runtime error remains visible in overlay or Panel. |
| `commandValidation.validatePayload` | Payload field change/submit | Command id and payload draft. | Command-validation contract. | Submit enabled and command can run. | Field and summary errors shown; no command execution. |

### Validation and security

- Overlay descriptor kind must be one of the declared `OverlayKind` values.
- Close/backdrop/Escape policies must be enforced consistently.
- Command payload and confirmation actions validate before executing command runtime.
- Overlay content must be contract-defined shell UI or approved product adapter, never raw injected HTML.
- Modal overlays must make background content inert to prevent accidental destructive interaction.

### Accessibility

- Modal overlays use `aria-modal="true"`, labelled title, and focus trap.
- Opening moves focus to the first meaningful element; closing restores focus to opener.
- `Escape` behavior follows overlay policy and must never silently discard unsafe work.
- Blocking errors use alert dialog semantics.
- Popovers have an owning control relationship through `aria-controls` or `aria-describedby` where applicable.

### Design tokens and styling

- Use overlay z-index, scrim, dialog/popover surface, border, shadow/elevation, focus ring, spacing, destructive action, disabled, and validation tokens from theme contract.
- OverlayHost does not define product-specific dialog styling.

### Generated files and dependency links

- Direct dependencies: [[ApplicationShell/SemanticShell/05-frontend/shell-components]], [[ApplicationShell/SemanticShell/04-contracts/theme-contract]], and [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]].
- Generated files: no OverlayHost-specific generated file is declared here. Theme and operation-overlay generated declarations may be consumed only through the generated-file policy already recorded in this spec file.

### Acceptance criteria

- [ ] OverlayHost renders all declared overlay kinds through one managed stack.
- [ ] Modal overlays trap focus, block background interaction, and restore focus on close.
- [ ] Settings opens through OverlayHost; operation overlays delegate to OperationDialog.
- [ ] Confirmation and payload overlays validate before command execution.
- [ ] Invalid overlay descriptors show shell error behavior rather than crashing.

### Verification steps

1. Open and close each overlay kind with pointer and keyboard.
2. Verify focus trap, focus return, backdrop policy, and `Escape` policy.
3. Verify operation overlay is rendered by `OperationDialog` and enforces close policy.
4. Verify payload validation blocks invalid command execution.
5. Run required frontend checks from [[ApplicationShell/SemanticShell/08-quality/required-checks]].

## Spec amendment — Settings surface and closed-overlay hit testing — 2026-05-21

OverlayHost is the only owner of modal and non-modal overlay stack behavior. The Settings surface amendment adds these hard requirements:

- Settings opens as `overlay.settings` and renders [[ApplicationShell/SemanticShell/05-frontend/settings-modal|Settings Surface]].
- OverlayHost owns the Settings opener, open descriptor, focus trap, close policy, backdrop, and focus return. A document-level click listener is not the primary settings-opening architecture.
- A closed dialog, closed popover, or inactive overlay descriptor must render **no full-screen element with `pointer-events: auto`**.
- Any overlay wrapper that remains mounted for animation must have inert/pointer-disabled closed state and must not block ActivityBar, ExplorerPane, EditorArea, SecondarySideBar, or Panel hit testing.
- Modal overlays block background only while their descriptor is open and topmost.
- After an overlay closes, a browser interaction test must prove background controls are clickable.

### Closed overlay acceptance tests

| Test | Required result |
|---|---|
| Render Settings with no nested confirmation dialogs open | No invisible dialog overlay intercepts clicks inside Settings. |
| Close Settings | ActivityBar settings icon, activity buttons, Explorer tree nodes, EditorArea controls, and Panel controls receive pointer events. |
| Mount User Management with create/delete dialogs closed | No closed dialog overlay intercepts shell clicks. |
| Open then close a Dialog primitive | Pointer hit testing returns to the previously focused shell region. |
| Open operation dialog with `blocked-while-running` | Background is inert only while the operation dialog is open; close is denied only by explicit close policy. |

## Spec amendment — User Management overlay kind — 2026-05-21

OverlayHost must support first-class shell User Management with the same stack/focus/backdrop rules as Settings.

Overlay kind addition:

```ts
type OverlayKind =
  | 'settings'
  | 'user-management'
  | 'confirm'
  | 'command-payload'
  | 'operation'
  | 'login'
  | 'error'
  | 'escaping-popover'
```

User Management overlay requirements:

- Opened by `topbar.userManagement.open` for admins only.
- Renders [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]].
- May open nested create/reset/delete dialogs through the same overlay stack.
- Background is inert only while the overlay is open.
- When closed, no nested closed dialog leaves pointer-blocking DOM.
- Focus returns to the TopBar manage-users icon.
