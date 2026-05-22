---
id: leumitdb-manual-save-restore-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Manual Save Restore Flow

## E2E Name

`management-manual-save-restore-authoring-state`

## Seed State

```text
logged-in LeumitDB user: asaf
metadata set Claims L0 exists
virtual database claims exists
saved states: none
```

## Save Happy Path

1. User opens `Management` activity.
2. User selects `Saved states`.
3. User clicks `Save current state`.
4. Modal asks for name.
5. User enters `before-claims-change`.
6. User confirms.
7. Backend saves current authoring data.
8. Saved states list shows `before-claims-change`.

## Restore Happy Path

1. User selects saved state `before-claims-change`.
2. User clicks `Restore`.
3. Confirm modal opens.
4. User confirms.
5. Backend restores saved authoring data.
6. Shell reloads affected activities.
7. Metadata Catalog and Virtual Databases show restored data.

## Scope

Saved state covers shared LeumitDB authoring data only. Server runtime state is restarted or recomputed.

### Saved object scope

Included in a saved state:

- metadata catalog authoring overlays: metadata-set membership, manual L0 relationships, accepted/rejected relationship proposals, and non-refreshed display/grouping annotations;
- virtual database authoring records: draft definitions, compile/publish metadata, validation results that are part of the authoring record, and references to published metadata objects by stable id;
- management configuration that is explicitly marked as shared product authoring configuration.

Excluded from a saved state:

- LeumitDB user accounts, roles, password hashes, active sessions, CSRF tokens, and audit/operation logs;
- IBM i connection profile credentials or secret material, Avatica Basic-auth credentials, runtime Avatica sessions, Calcite caches, and live IBM i connections;
- refreshed IBM i source facts except for stable references needed to reconnect authored overlays after refresh;
- per-user private connection profiles unless a successor security spec explicitly marks profile metadata as restorable.

### Permission and restore boundary

- Save and restore are admin-only management actions. Non-admin enabled users may see shared authoring results through normal product surfaces but cannot create, delete, or restore saved states.
- A saved state is a global snapshot of shared authoring objects, not a personal backup. Restoring it may replace global authoring records for all enabled users after explicit confirmation.
- Restore must not overwrite another user's private connection profiles, credentials, user account state, sessions, or audit history. If restored VDB authoring references a profile name that is absent for the current runtime user, the VDB remains authored but runtime execution is blocked with a missing-profile validation error.
- Admin override applies only to shared authoring objects in the included scope above. It does not grant visibility into or recovery of raw passwords/secrets.

## UI Assertions

```text
saved state appears as explorer item
restore requires confirmation
restore result refreshes Metadata Catalog tree
restore result refreshes Virtual Databases tree
```

## Purpose

Define the user/system behavior for Manual Save Restore Flow so it can be implemented and tested without inventing missing steps.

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

- User-visible steps render in the activity layout named by the flow.
- Commands appear through declared toolbar/context/menu placements.
- Blocking progress renders in OperationDialog; durable output renders in Panel when requested.

## Failure behavior

- Required selection or input missing: command disabled or inline validation message.
- Backend rejection: show validation/error result and keep editable state intact.
- Operation failure: terminal OperationDialog failure plus Panel summary when routed.
- Unavailable data: show loading/error/empty state in the owning pane.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- E2E check: happy path and rejection path are both asserted.
- Contract check: requests/results/events match referenced contracts.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]
Task row: `IRT-014`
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
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `management.activity` and node `manual.save.restore`. |
| ActivityBar item | `management.activity` labelled `Management`. |
| ExplorerPane group/node | Group `Administration`; node id `management.activity.manual.save.restore` labelled `Manual Save Restore Flow`. |
| EditorArea surface id | `leumitdb.manual.save.restore.surface`. |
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
| `leumitdb.manual.save.restore.open` | Manual Save Restore Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.manual.save.restore.open` | `data-testid="leumitdb.manual.save.restore.open"; aria-label="Open Manual Save Restore Flow"` |
| `leumitdb.manual.save.restore.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.manual.save.restore.refresh` | `data-testid="leumitdb.manual.save.restore.refresh"` |
| `leumitdb.manual.save.restore.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.manual.save.restore.filter.local` | `data-testid="leumitdb.manual.save.restore.search"` |
| `leumitdb.manual.save.restore.list` | Manual Save Restore Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.manual.save.restore.select` | `data-testid="leumitdb.manual.save.restore.list"; role="tree" or role="table"` |
| `leumitdb.manual.save.restore.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.manual.save.restore.apply` | `data-testid="leumitdb.manual.save.restore.primary"` |
| `leumitdb.manual.save.restore.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.manual.save.restore.select` | `data-testid="leumitdb.manual.save.restore.details"` |
| `leumitdb.manual.save.restore.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.manual.save.restore.cancel` | `data-testid="leumitdb.manual.save.restore.cancel"` |
| `leumitdb.manual.save.restore.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.manual.save.restore.submit` | `data-testid="leumitdb.manual.save.restore.submit"` |
| `leumitdb.manual.save.restore.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.manual.save.restore.error"; role="alert"` |
| `leumitdb.manual.save.restore.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.manual.save.restore.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.manual.save.restore.open` | ActivityBar/Explorer/menu selection | `ManualSaveRestoreContribution.open` | `local shell selection` | `none` | `ManualSaveRestoreViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.manual.save.restore.refresh` | Refresh button or initial load | `ManualSaveRestoreApi.refresh` | `GET /api/leumitdb/manual-save-restore` | `query params from filter state` | `ManualSaveRestoreView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.manual.save.restore.validate` | Field blur, form submit, or explicit validate command | `ManualSaveRestoreApi.validate` | `POST /api/leumitdb/manual-save-restore/validate or backend validation service` | `ManualSaveRestoreRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.manual.save.restore.apply` | Primary action / Apply / Save / Compile | `ManualSaveRestoreApi.apply` | `POST /api/leumitdb/manual-save-restore` | `ManualSaveRestoreRequest` | `ManualSaveRestoreResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.manual.save.restore.cancel` | Cancel button or Escape | `ManualSaveRestoreDialog.cancel` | `local UI-only` | `none` | `ManualSaveRestoreViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/management/manual-save-restore.md` plus row `IRT-014` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-014`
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
| GF-IRT-014-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
