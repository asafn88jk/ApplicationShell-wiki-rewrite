---
id: leumitdb-validate-with-jena-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/02-flows/resources/guides/validation-flow-guide.md
testingDeps: []
---

# Backend Validation With Jena Flow

Backend validation may project LeumitDB model data into Jena graphs and run SHACL checks.

```text
command request
→ load saved state
→ update Jena projection
→ run product checks
→ run SHACL checks
→ map blocking findings to issue targets
→ return result to the save/compile/publish/import caller
```

Jena supports backend validation and graph-shaped projections.

Jena does not serve SQL clients.

## Resources

- [[ApplicationShell/LeumitDB/02-flows/resources/guides/validation-flow-guide]]

## Purpose

Define backend validation behavior so save/compile/publish/import commands can return blocking issues without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- Validation is normally invoked by save/compile/publish/import commands. Blocking issues render as an editor-top banner on the active surface. Blocking progress renders in OperationDialog only for long-running operations.

## Failure behavior

- Required selection or input missing: command disabled or inline field message.
- Backend rejection: show editor-top blocking issue and keep editable state intact.
- Operation failure: terminal OperationDialog failure and editor-top blocking issue when it blocks the current editor.
- Unavailable data: show loading/error/empty state in the owning pane.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- E2E check: happy path and rejection path are both asserted.
- Contract check: requests/results/events match referenced contracts.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-009`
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
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `operations.activity` and node `validate.with.jena`. |
| ActivityBar item | `operations.activity` labelled `Operations`. |
| ExplorerPane group/node | Group `Operation Queue`; node id `operations.activity.validate.with.jena` labelled `Backend Validation With Jena Flow`. |
| EditorArea surface id | `leumitdb.validate.with.jena.surface`. |
| SecondarySideBar behavior | Shows selected object details and allowed commands; shows empty guidance when no selection exists. |
| Panel behavior | Shows last command result, validation issues, query output, or operation log depending on command result target. |
| OverlayHost/dialog/toast behavior | Create/edit/delete/compile/apply operations that need confirmation or progress use OverlayHost/OperationDialog. |
| Current-user/session prerequisite | `GET /api/leumitdb/me` must succeed before this surface is reachable. |
| Role visibility | Admin-only commands are hidden or disabled for non-admin users; normal read commands remain visible when allowed by product policy. |
| Unauthenticated behavior | Redirect to login state; do not mount this contribution. |
| Forbidden behavior | Render forbidden state in EditorArea with no destructive controls. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.validate.with.jena.open` | Backend Validation With Jena Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.validate.with.jena.open` | `data-testid="leumitdb.validate.with.jena.open"; aria-label="Open Backend Validation With Jena Flow"` |
| `leumitdb.validate.with.jena.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.validate.with.jena.refresh` | `data-testid="leumitdb.validate.with.jena.refresh"` |
| `leumitdb.validate.with.jena.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.validate.with.jena.filter.local` | `data-testid="leumitdb.validate.with.jena.search"` |
| `leumitdb.validate.with.jena.list` | Backend Validation With Jena Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.validate.with.jena.select` | `data-testid="leumitdb.validate.with.jena.list"; role="tree" or role="table"` |
| `leumitdb.validate.with.jena.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.validate.with.jena.apply` | `data-testid="leumitdb.validate.with.jena.primary"` |
| `leumitdb.validate.with.jena.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.validate.with.jena.select` | `data-testid="leumitdb.validate.with.jena.details"` |
| `leumitdb.validate.with.jena.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.validate.with.jena.cancel` | `data-testid="leumitdb.validate.with.jena.cancel"` |
| `leumitdb.validate.with.jena.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.validate.with.jena.submit` | `data-testid="leumitdb.validate.with.jena.submit"` |
| `leumitdb.validate.with.jena.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.validate.with.jena.error"; role="alert"` |
| `leumitdb.validate.with.jena.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.validate.with.jena.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.validate.with.jena.open` | ActivityBar/Explorer/menu selection | `ValidateWithJenaContribution.open` | `local shell selection` | `none` | `ValidateWithJenaViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.validate.with.jena.refresh` | Refresh button or initial load | `ValidateWithJenaApi.refresh` | `GET /api/leumitdb/validate-with-jena` | `query params from filter state` | `ValidateWithJenaView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.validate.with.jena.validate` | Field blur, form submit, or explicit validate command | `ValidateWithJenaApi.validate` | `POST /api/leumitdb/validate-with-jena/validate or backend validation service` | `ValidateWithJenaRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.validate.with.jena.apply` | Primary action / Apply / Save / Compile | `ValidateWithJenaApi.apply` | `POST /api/leumitdb/validate-with-jena` | `ValidateWithJenaRequest` | `ValidateWithJenaResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.validate.with.jena.cancel` | Cancel button or Escape | `ValidateWithJenaDialog.cancel` | `local UI-only` | `none` | `ValidateWithJenaViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena.md` plus row `IRT-009` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-009`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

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
| GF-IRT-009-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
