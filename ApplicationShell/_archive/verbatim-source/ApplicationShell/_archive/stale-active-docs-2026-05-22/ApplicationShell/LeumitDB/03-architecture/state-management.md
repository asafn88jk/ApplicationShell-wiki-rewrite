---
id: leumitdb-state-management
status: draft
kind: architecture
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/03-architecture/state-management.md
  - ApplicationShell/LeumitDB/03-architecture/activity-model.md
testingDeps:
  - LeumitDB backend running
  - LeumitDB frontend running
---

# State Management

## Purpose

Map LeumitDB state to the SemanticShell state buckets.

See [[ApplicationShell/SemanticShell/03-architecture/state-management|SemanticShell state-management]].

## State buckets

| State | Bucket | Owner |
|---|---|---|
| active activity | shell store | SemanticShell |
| selected connection profile | shell primary selection | SemanticShell |
| selected metadata set/object | shell primary selection | SemanticShell |
| selected graph node/edge/schema grouping | shell secondary selection | SemanticShell graph surface |
| form input draft | component state | surface host / form component |
| operation dialog progress/logs | operation state | OverlayHost / command runtime |
| loaded users | server state cache | frontend query client |
| loaded connection profiles | server state cache | frontend query client |
| active runtime connection | server state cache + backend saved/session state | LeumitDB backend |
| metadata catalog graph projection | server state cache | LeumitDB backend/contribution |
| virtual database editor model | server state cache | LeumitDB backend/contribution |
| users, profiles, catalogs, virtual databases, saved states | backend saved data | LeumitDB backend |

## Rules

- Do not store connection profile objects in shell store.
- Do not store metadata object bodies in shell store.
- Shell store may hold selected ids and layout state.
- Active runtime connection is per logged-in user and loaded from backend.
- Import/refresh progress belongs to OperationDialog state while running.
- Completed import/refresh results may also appear in Panel or the editor status area.
- Metadata catalog graph layout is part of the graph/surface model, not global shell layout.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- State follows [[ApplicationShell/spec-system|Spec System]] buckets: component state, shell store, server state cache, backend saved data, and operation state where needed.

## Contracts

- [[ApplicationShell/SemanticShell/03-architecture/state-management]]
- [[ApplicationShell/LeumitDB/03-architecture/activity-model]]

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
Task row: `IRT-033`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.state.management.open` | State Management | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.state.management.open` | `data-testid="leumitdb.state.management.open"; aria-label="Open State Management"` |
| `leumitdb.state.management.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.state.management.refresh` | `data-testid="leumitdb.state.management.refresh"` |
| `leumitdb.state.management.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.state.management.filter.local` | `data-testid="leumitdb.state.management.search"` |
| `leumitdb.state.management.list` | State Management list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.state.management.select` | `data-testid="leumitdb.state.management.list"; role="tree" or role="table"` |
| `leumitdb.state.management.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.state.management.apply` | `data-testid="leumitdb.state.management.primary"` |
| `leumitdb.state.management.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.state.management.select` | `data-testid="leumitdb.state.management.details"` |
| `leumitdb.state.management.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.state.management.cancel` | `data-testid="leumitdb.state.management.cancel"` |
| `leumitdb.state.management.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.state.management.submit` | `data-testid="leumitdb.state.management.submit"` |
| `leumitdb.state.management.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.state.management.error"; role="alert"` |
| `leumitdb.state.management.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.state.management.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.state.management.open` | ActivityBar/Explorer/menu selection | `StateManagementContribution.open` | `local shell selection` | `none` | `StateManagementViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.state.management.refresh` | Refresh button or initial load | `StateManagementApi.refresh` | `GET /api/leumitdb/state-management` | `query params from filter state` | `StateManagementView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.state.management.validate` | Field blur, form submit, or explicit validate command | `StateManagementApi.validate` | `POST /api/leumitdb/state-management/validate or backend validation service` | `StateManagementRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.state.management.apply` | Primary action / Apply / Save / Compile | `StateManagementApi.apply` | `POST /api/leumitdb/state-management` | `StateManagementRequest` | `StateManagementResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.state.management.cancel` | Cancel button or Escape | `StateManagementDialog.cancel` | `local UI-only` | `none` | `StateManagementViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-033-001: State Management has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-033-002: Missing items `IR-03, IR-04, IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-033-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-033-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/03-architecture/state-management.md` plus row `IRT-033` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-033`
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
| GF-IRT-033-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
