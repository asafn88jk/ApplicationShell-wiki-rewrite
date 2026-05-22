---
id: semantic-manual-save-restore
status: draft
kind: backend
owner: SemanticShell
implementationDeps: []
testingDeps: []
---

# Manual Save Restore

Backend provides save, list, restore, and delete for saved states.

No automatic save requirement in current scope.

## Purpose

Define backend behavior for Manual Save Restore.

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
Task row: `IRT-265`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-05 — Backend behavior manifest | satisfied | See `IR-05` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone product route; this is mounted by the host product through `AppShell` contribution registration. |
| ActivityBar item | Host activity selects `shell.platform` only when a contribution declares this slice. |
| ExplorerPane group/node | Explorer group `Platform` owns navigation nodes for `manual.save.restore` when the slice is visible. |
| EditorArea surface id | `semanticshell.manual.save.restore.surface`. |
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
| `shell.manual.save.restore.open` | Manual Save Restore | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `shell.manual.save.restore.open` | `data-testid="shell.manual.save.restore.open"; aria-label="Open Manual Save Restore"` |
| `shell.manual.save.restore.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `shell.manual.save.restore.refresh` | `data-testid="shell.manual.save.restore.refresh"` |
| `shell.manual.save.restore.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `shell.manual.save.restore.filter.local` | `data-testid="shell.manual.save.restore.search"` |
| `shell.manual.save.restore.list` | Manual Save Restore list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `shell.manual.save.restore.select` | `data-testid="shell.manual.save.restore.list"; role="tree" or role="table"` |
| `shell.manual.save.restore.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `shell.manual.save.restore.apply` | `data-testid="shell.manual.save.restore.primary"` |
| `shell.manual.save.restore.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `shell.manual.save.restore.select` | `data-testid="shell.manual.save.restore.details"` |
| `shell.manual.save.restore.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `shell.manual.save.restore.cancel` | `data-testid="shell.manual.save.restore.cancel"` |
| `shell.manual.save.restore.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `shell.manual.save.restore.submit` | `data-testid="shell.manual.save.restore.submit"` |
| `shell.manual.save.restore.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="shell.manual.save.restore.error"; role="alert"` |
| `shell.manual.save.restore.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="shell.manual.save.restore.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `shell.manual.save.restore.open` | ActivityBar/Explorer/menu selection | `ManualSaveRestoreContribution.open` | `local shell selection` | `none` | `ManualSaveRestoreViewState` | select activity/node and render surface | forbidden or empty state |
| `shell.manual.save.restore.refresh` | Refresh button or initial load | `ManualSaveRestoreApi.refresh` | `GET SemanticShell command runtime service` | `query params from filter state` | `ManualSaveRestoreView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `shell.manual.save.restore.validate` | Field blur, form submit, or explicit validate command | `ManualSaveRestoreApi.validate` | `POST SemanticShell command runtime service/validate or backend validation service` | `ManualSaveRestoreCommandInput` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `shell.manual.save.restore.apply` | Primary action / Apply / Save / Compile | `ManualSaveRestoreApi.apply` | `POST SemanticShell command runtime service` | `ManualSaveRestoreCommandInput` | `ManualSaveRestoreCommandResult` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `shell.manual.save.restore.cancel` | Cancel button or Escape | `ManualSaveRestoreDialog.cancel` | `local UI-only` | `none` | `ManualSaveRestoreViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-05 backend behavior manifest

| Backend item | Required class/file pattern | Responsibility |
|---|---|---|
| Controller/API | `com.applicationshell.semanticshell.api.ManualSaveRestoreController` | Owns HTTP or command entrypoints; no domain logic beyond request mapping. |
| Service | `com.applicationshell.semanticshell.service.ManualSaveRestoreService` | Owns transaction boundary, product-rule validation, orchestration, and error mapping. |
| Repository/adapter | `com.applicationshell.semanticshell.persistence.ManualSaveRestoreRepository` or `com.applicationshell.semanticshell.adapter.ManualSaveRestoreAdapter` | Owns stored data or external runtime access when this slice persists or calls external systems. |
| DTO mapper | `com.applicationshell.semanticshell.api.ManualSaveRestoreMapper` | Maps generated/request DTOs to domain commands and response DTOs. |
| Tests | `com.applicationshell.semanticshell.api.ManualSaveRestoreControllerTest`, `ManualSaveRestoreServiceTest` | Covers validation, permission failure, unavailable dependency, and success path. |

Transaction boundary: `ManualSaveRestoreService` opens the write transaction only after DTO/schema and permission validation pass. Logging rule: logs include correlation id and command id but never passwords, connection secrets, SQL result payloads, or credential fields. Unavailable environment behavior: return typed unavailable error and keep saved state unchanged.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/SemanticShell/06-backend/manual-save-restore.md` plus row `IRT-265` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-007-semanticshell-architecture-backend-adapter/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-265`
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
| GF-IRT-265-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
