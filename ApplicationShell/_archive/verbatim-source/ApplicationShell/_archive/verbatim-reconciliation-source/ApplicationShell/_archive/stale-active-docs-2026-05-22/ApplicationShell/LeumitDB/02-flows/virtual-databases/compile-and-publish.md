---
id: leumitdb-compile-and-publish-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/commands.md
  - ApplicationShell/LeumitDB/04-contracts/operation-overlays.md
  - ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md
testingDeps:
  - virtual database authoring backend implemented
  - compile backend implemented
  - publish backend implemented
  - OperationDialog implemented
---

# Compile And Publish Flow

## E2E Name

`virtual-database-compile-publish-avatica-ready`

## Seed State

```text
logged-in LeumitDB user: asaf
virtual database: claims
schema namespace: BILLING
L1 mapping: CLAIMS from LDBFIX.SQL_CLAIM
L2 object: BILLING.CLAIMS_ENRICHED
L3 saved query: BILLING.CLAIM_SUMMARY
metadata object exists in global metadata set
compile validation passes
Avatica server running on port 8765
```

## Happy Path

1. User opens `Virtual Databases` activity.
2. User selects virtual database `claims`.
3. Editor shows L1 mappings and L2/L3 schema namespaces.
4. User clicks `Compile`.
5. Backend validates as part of compile.
6. Backend builds Calcite model artifact for `claims`.
7. Editor shows compile result with generated L2/L3 namespace/object counts.
8. User clicks `Publish`.
9. Backend validates publish preconditions.
10. Backend marks compiled model for `claims` published.
11. Management Avatica panel shows JDBC URL examples for `claims`.

## Expected API Calls

```text
POST /api/leumitdb/commands compileVirtualDatabase
POST /api/leumitdb/commands publishVirtualDatabase
GET  /api/leumitdb/status
```

Publish result includes:

```json
{
  "virtualDatabaseId": "claims",
  "published": true,
  "avaticaPath": "/avatica/claims/{connectionProfileName}"
}
```

## UI Assertions

```text
Publish disabled until compile succeeds
Compile result shows L2/L3 namespace and object counts
Published indicator visible for claims
JDBC URL example includes /avatica/claims/PROD when profile PROD exists
```

## Backend Effects

```text
published virtual database id claims is available to Avatica
compiled model does not store IBM i username/password
compiled model does not bind objects to a connection profile
```

## Rejection Cases

Compile validation fails:

```text
Compile is rejected.
Publish remains disabled.
Blocking issue banner appears at the top of the active editor pane.
```

Compile fails:

```text
Publish remains disabled.
Compile errors appear as a blocking issue banner at the top of the active editor pane.
```

## Purpose

Define the user/system behavior for Compile And Publish Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/commands]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]
- [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md|schema-compile-publish]]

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
Task row: `IRT-019`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `virtualDatabases.activity` and node `compile.and.publish`. |
| ActivityBar item | `virtualDatabases.activity` labelled `Virtual Databases`. |
| ExplorerPane group/node | Group `Virtual Databases`; node id `virtualDatabases.activity.compile.and.publish` labelled `Compile And Publish Flow`. |
| EditorArea surface id | `leumitdb.compile.and.publish.surface`. |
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
| `leumitdb.compile.and.publish.open` | Compile And Publish Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.compile.and.publish.open` | `data-testid="leumitdb.compile.and.publish.open"; aria-label="Open Compile And Publish Flow"` |
| `leumitdb.compile.and.publish.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.compile.and.publish.refresh` | `data-testid="leumitdb.compile.and.publish.refresh"` |
| `leumitdb.compile.and.publish.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.compile.and.publish.filter.local` | `data-testid="leumitdb.compile.and.publish.search"` |
| `leumitdb.compile.and.publish.list` | Compile And Publish Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.compile.and.publish.select` | `data-testid="leumitdb.compile.and.publish.list"; role="tree" or role="table"` |
| `leumitdb.compile.and.publish.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.compile.and.publish.apply` | `data-testid="leumitdb.compile.and.publish.primary"` |
| `leumitdb.compile.and.publish.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.compile.and.publish.select` | `data-testid="leumitdb.compile.and.publish.details"` |
| `leumitdb.compile.and.publish.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.compile.and.publish.cancel` | `data-testid="leumitdb.compile.and.publish.cancel"` |
| `leumitdb.compile.and.publish.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.compile.and.publish.submit` | `data-testid="leumitdb.compile.and.publish.submit"` |
| `leumitdb.compile.and.publish.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.compile.and.publish.error"; role="alert"` |
| `leumitdb.compile.and.publish.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.compile.and.publish.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish.md` plus row `IRT-019` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-019`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/operation-overlays` | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]; source spec [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/commands/requirements]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-request.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-result.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/selection-ref.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/invalid-command-id.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-import-command-request.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-rejected-result.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/contract-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/executable-checks]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/gap-closure-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/requirements]] | requirements input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-dialog-action.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-log-entry.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-event.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-request.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-state.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-progress.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/commands/operation-overlay-commands.yaml]] | command catalog input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/invalid-operation-overlay-event-password-log.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/valid-operation-overlay-event-import-started.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/valid-operation-overlay-event-progress.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/contract-tests]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/executable-checks]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/gap-closure-tests]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-019-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-019-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-019-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-019-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-019-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-019-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
