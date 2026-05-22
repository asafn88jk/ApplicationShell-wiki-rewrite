---
id: leumitdb-manage-metadata-sets-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree.md
  - ApplicationShell/LeumitDB/02-flows/resources/guides/metadata-import-refresh-flow-guide.md
testingDeps:
  - metadata set CRUD backend implemented
  - metadata catalog frontend implemented
---

# Manage Metadata Sets Flow

## E2E Name

`metadata-catalog-manage-set-and-namespace`

## Seed State

```text
logged-in LeumitDB user: asaf
active runtime connection: PROD
global metadata set: empty
named metadata sets: none
```

## Create Set Happy Path

1. User opens `Metadata Catalog` activity.
2. Explorer shows empty state: `No metadata sets`.
3. User clicks `New metadata set`.
4. Editor opens metadata set form.
5. User enters `Claims L0`.
6. User clicks `Save`.
7. Explorer shows `Claims L0`.
8. Editor shows set properties.

## Add Input SQL Names

1. User selects `Claims L0`.
2. User adds input SQL names:

```text
BILLING.CLAIMS
BILLING.CLAIMIX
```

3. User clicks `Save inputs`.
4. Inputs appear in metadata set editor.
5. Inputs do not appear as explorer nodes.

## Add Schema Namespace

1. User clicks `New namespace`.
2. User enters `Claims`.
3. User saves.
4. Explorer shows:

```text
Claims L0
  Claims
```

## UI Assertions

```text
input SQL names are visible in editor/inspector only
input SQL names are not explorer rows
schema namespace appears one level below metadata set
no deeper namespace nesting is available
```

## Data Rules

A named metadata set stores:

```text
set id
set name
input SQL names
membership references to global imported objects
optional one-level schema namespace assignments
```

It does not store imported object copies.

## Resources

- [[ApplicationShell/LeumitDB/02-flows/resources/guides/metadata-import-refresh-flow-guide]]

## Purpose

Define the user/system behavior for Manage Metadata Sets Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]
- [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree]]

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
Task row: `IRT-016`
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
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `metadataCatalog.activity` and node `manage.metadata.sets`. |
| ActivityBar item | `metadataCatalog.activity` labelled `Metadata Catalog`. |
| ExplorerPane group/node | Group `Metadata Sets`; node id `metadataCatalog.activity.manage.metadata.sets` labelled `Manage Metadata Sets Flow`. |
| EditorArea surface id | `leumitdb.manage.metadata.sets.surface`. |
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
| `leumitdb.manage.metadata.sets.open` | Manage Metadata Sets Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.manage.metadata.sets.open` | `data-testid="leumitdb.manage.metadata.sets.open"; aria-label="Open Manage Metadata Sets Flow"` |
| `leumitdb.manage.metadata.sets.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.manage.metadata.sets.refresh` | `data-testid="leumitdb.manage.metadata.sets.refresh"` |
| `leumitdb.manage.metadata.sets.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.manage.metadata.sets.filter.local` | `data-testid="leumitdb.manage.metadata.sets.search"` |
| `leumitdb.manage.metadata.sets.list` | Manage Metadata Sets Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.manage.metadata.sets.select` | `data-testid="leumitdb.manage.metadata.sets.list"; role="tree" or role="table"` |
| `leumitdb.manage.metadata.sets.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.manage.metadata.sets.apply` | `data-testid="leumitdb.manage.metadata.sets.primary"` |
| `leumitdb.manage.metadata.sets.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.manage.metadata.sets.select` | `data-testid="leumitdb.manage.metadata.sets.details"` |
| `leumitdb.manage.metadata.sets.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.manage.metadata.sets.cancel` | `data-testid="leumitdb.manage.metadata.sets.cancel"` |
| `leumitdb.manage.metadata.sets.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.manage.metadata.sets.submit` | `data-testid="leumitdb.manage.metadata.sets.submit"` |
| `leumitdb.manage.metadata.sets.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.manage.metadata.sets.error"; role="alert"` |
| `leumitdb.manage.metadata.sets.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.manage.metadata.sets.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.manage.metadata.sets.open` | ActivityBar/Explorer/menu selection | `ManageMetadataSetsContribution.open` | `local shell selection` | `none` | `ManageMetadataSetsViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.manage.metadata.sets.refresh` | Refresh button or initial load | `ManageMetadataSetsApi.refresh` | `GET /api/leumitdb/manage-metadata-sets` | `query params from filter state` | `ManageMetadataSetsView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.manage.metadata.sets.validate` | Field blur, form submit, or explicit validate command | `ManageMetadataSetsApi.validate` | `POST /api/leumitdb/manage-metadata-sets/validate or backend validation service` | `ManageMetadataSetsRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.manage.metadata.sets.apply` | Primary action / Apply / Save / Compile | `ManageMetadataSetsApi.apply` | `POST /api/leumitdb/manage-metadata-sets` | `ManageMetadataSetsRequest` | `ManageMetadataSetsResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.manage.metadata.sets.cancel` | Cancel button or Escape | `ManageMetadataSetsDialog.cancel` | `local UI-only` | `none` | `ManageMetadataSetsViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/metadata-catalog/manage-metadata-sets.md` plus row `IRT-016` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-016`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/surface-bindings` | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]]; source spec [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]]; manifest N/A: no pack-local codegen manifest currently declared. | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/requirements]] | requirements input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/secondary-selection.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/schemas/surface-binding-manifest.schema.json]] | schema input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-command-bar-context-menu-drift.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/invalid-secondary-selection-retained.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-metadata-graph-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-sql-code-secondary-selection.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/examples/valid-surface-bindings.json]] | fixture/example input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-cases.yaml]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/contract-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/executable-checks]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/tests/gap-closure-tests]] | contract test input for `LeumitDB/surface-bindings` | N/A: no generated target manifest for this pack. | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-016-001 | N/A | Direct dependency `LeumitDB/surface-bindings` has no generated target manifest yet. | N/A | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec]] | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | N/A until manifest exists | Add `codegen/target-files.md` or `codegen/targets.yaml` before claiming generated output. | `pnpm --dir ApplicationShell/frontend codegen:check` remains required. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
