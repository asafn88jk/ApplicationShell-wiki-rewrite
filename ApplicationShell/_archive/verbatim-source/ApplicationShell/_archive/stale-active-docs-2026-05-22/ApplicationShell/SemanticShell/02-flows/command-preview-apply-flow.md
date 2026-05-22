---
id: command-preview-apply-flow
status: draft
kind: flow
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Command Preview Apply Flow

```mermaid
flowchart TD
  UI[Explorer menu or editor toolbar] --> Request[Command request]
  Request --> Shape[Check request shape]
  Shape --> Validate[Backend validation]
  Validate -->|invalid| Rejected[Rejected result]
  Validate -->|valid preview| Preview[Preview]
  Validate -->|valid apply| Apply[Apply]
  Preview --> Result[Command result]
  Apply --> Result
  Rejected --> Result
  Result --> Refresh[Refresh affected data]
```

Rules:

- Preview does not write saved data.
- Apply writes saved data only after validation passes.
- Rejected result returns user-facing validation issues.

## Purpose

Define the user/system behavior for Command Preview Apply Flow so it can be implemented and tested without inventing missing steps.

## Owner

- SemanticShell owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- User-visible steps render in the activity layout named by the flow.
- Commands appear through declared toolbar/context/menu placements.
- Blocking progress renders in OperationDialog; durable output renders in Panel when requested.

## Failure behavior

- Required selection or input missing: command disabled or inline validation message.
- Backend rejection: show validation/error result and keep editable state intact.
- Operation failure: terminal OperationDialog failure plus Panel summary when routed.
- Unavailable data: show loading/error/empty state in the owning pane.

## Checks

- Covered by [[ApplicationShell/SemanticShell/08-quality/required-checks]].
- E2E check: happy path and rejection path are both asserted.
- Contract check: requests/results/events match referenced contracts.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/packet]]
Task row: `IRT-197`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone product route; this is mounted by the host product through `AppShell` contribution registration. |
| ActivityBar item | Host activity selects `shell.platform` only when a contribution declares this slice. |
| ExplorerPane group/node | Explorer group `Platform` owns navigation nodes for `command.preview.apply.flow` when the slice is visible. |
| EditorArea surface id | `semanticshell.command.preview.apply.flow.surface`. |
| SecondarySideBar behavior | Shows selected-object details when the slice publishes secondary selection; otherwise shows empty guidance. |
| Panel behavior | Shows command result, validation result, or log output routed by the command runtime. |
| OverlayHost/dialog/toast behavior | Blocking commands use `OperationDialog`; non-blocking status uses toast or Panel. |
| Current-user/session prerequisite | Inherited from the host product; SemanticShell does not create product login. |
| Role visibility | Contribution decides visibility; shell hides activities whose contribution predicate is false. |
| Unauthenticated behavior | Inherited from host product before SemanticShell mounts. |
| Forbidden behavior | Shell renders disabled/forbidden contribution state without mounting product internals. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `shell.command.preview.apply.flow.open` | Command Preview Apply Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.command.preview.apply.flow.open` | `data-testid="shell.command.preview.apply.flow.open"; aria-label="Open Command Preview Apply Flow"` |
| `shell.command.preview.apply.flow.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.command.preview.apply.flow.refresh` | `data-testid="shell.command.preview.apply.flow.refresh"` |
| `shell.command.preview.apply.flow.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.command.preview.apply.flow.filter.local` | `data-testid="shell.command.preview.apply.flow.search"` |
| `shell.command.preview.apply.flow.list` | Command Preview Apply Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.command.preview.apply.flow.select` | `data-testid="shell.command.preview.apply.flow.list"; role="tree" or role="table"` |
| `shell.command.preview.apply.flow.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.command.preview.apply.flow.apply` | `data-testid="shell.command.preview.apply.flow.primary"` |
| `shell.command.preview.apply.flow.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.command.preview.apply.flow.select` | `data-testid="shell.command.preview.apply.flow.details"` |
| `shell.command.preview.apply.flow.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.command.preview.apply.flow.cancel` | `data-testid="shell.command.preview.apply.flow.cancel"` |
| `shell.command.preview.apply.flow.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.command.preview.apply.flow.submit` | `data-testid="shell.command.preview.apply.flow.submit"` |
| `shell.command.preview.apply.flow.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.command.preview.apply.flow.error"; role="alert"` |
| `shell.command.preview.apply.flow.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.command.preview.apply.flow.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.command.preview.apply.flow.open` | ActivityBar/Explorer/menu selection | `CommandPreviewApplyFlowContribution.open` | `local shell selection` | `none` | `CommandPreviewApplyFlowViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.command.preview.apply.flow.refresh` | Refresh button or initial load | `CommandPreviewApplyFlowApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `CommandPreviewApplyFlowView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.command.preview.apply.flow.validate` | Field blur, form submit, or explicit validate command | `CommandPreviewApplyFlowApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `CommandPreviewApplyFlowCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.command.preview.apply.flow.apply` | Primary action / Apply / Save / Compile | `CommandPreviewApplyFlowApi.apply` | `POST SemanticShell command runtime service` | `CommandPreviewApplyFlowCommandInput` | `CommandPreviewApplyFlowCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.command.preview.apply.flow.cancel` | Cancel button or Escape | `CommandPreviewApplyFlowDialog.cancel` | `local UI-only` | `none` | `CommandPreviewApplyFlowViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/02-flows/command-preview-apply-flow.md` plus row `IRT-197` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-197`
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
| GF-IRT-197-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
