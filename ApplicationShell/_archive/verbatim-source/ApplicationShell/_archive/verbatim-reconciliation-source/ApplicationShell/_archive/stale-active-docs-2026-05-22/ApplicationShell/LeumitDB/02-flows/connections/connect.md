---
id: leumitdb-connect-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles.md
  - ApplicationShell/LeumitDB/04-contracts/operation-overlays.md
  - ApplicationShell/LeumitDB/05-frontend/connections-tree.md
  - ApplicationShell/LeumitDB/02-flows/resources/guides/connection-profile-flow-guide.md
testingDeps:
  - LeumitDB frontend login implemented
  - connection profile CRUD backend implemented
  - active runtime connection implemented
  - OperationDialog implemented
  - reachable IBM i test server/profile available
---

# Connect Flow

## E2E Name

`connections-connect-active-runtime-profile`

## Seed State

```text
logged-in LeumitDB user: asaf
profile PROD exists for asaf
profile PROD is not active
profile PROD test succeeds
```

## Happy Path

1. User opens `Connections` activity.
2. User selects `PROD` in explorer.
3. Editor shows profile details and `Not connected`.
4. User clicks `Test connection`.
5. Backend opens direct JT400 JDBC connection using `PROD`.
6. Backend closes test connection.
7. Editor shows `Connection test passed`.
8. User clicks `Connect`.
9. Backend opens or verifies direct JT400 JDBC connection using `PROD`.
10. Backend marks `PROD` active for LeumitDB user `asaf`.
11. Explorer row `PROD` shows active indicator.
12. Editor shows `Connected`.

## Expected API Calls

```text
POST /api/leumitdb/connection-profiles/PROD/test
POST /api/leumitdb/connection-profiles/PROD/connect
GET  /api/leumitdb/connection-profiles
```

Connect response body:

```json
{
  "activeRuntimeConnection": {
    "username": "asaf",
    "connectionProfileName": "PROD"
  }
}
```

## Backend Effects

```text
activeRuntimeConnection[asaf] = PROD
no metadata import runs
no Avatica connection opens
```

## UI Assertions

```text
PROD explorer row has active indicator
editor status says Connected
Metadata Catalog import button becomes enabled after switching activities
password value is not rendered
```

## Disconnect

1. User clicks `Disconnect`.
2. Backend clears active runtime connection for `asaf`.
3. Explorer active indicator disappears.
4. Metadata Catalog import and refresh become disabled.

## Rejection Cases

Connection test fails:

```text
Connect button remains available only for retry.
No active runtime connection is set.
Editor shows backend error text.
```

Profile belongs to another user:

```text
POST /api/leumitdb/connection-profiles/PROD/connect rejects when PROD is not owned by current user.
```

## Resources

- [[ApplicationShell/LeumitDB/02-flows/resources/guides/connection-profile-flow-guide]]

## Purpose

Define the user/system behavior for Connect Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]
- [[ApplicationShell/LeumitDB/05-frontend/connections-tree]]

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
Task row: `IRT-006`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.connect.open` | Connect Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.connect.open` | `data-testid="leumitdb.connect.open"; aria-label="Open Connect Flow"` |
| `leumitdb.connect.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.connect.refresh` | `data-testid="leumitdb.connect.refresh"` |
| `leumitdb.connect.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.connect.filter.local` | `data-testid="leumitdb.connect.search"` |
| `leumitdb.connect.list` | Connect Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.connect.select` | `data-testid="leumitdb.connect.list"; role="tree" or role="table"` |
| `leumitdb.connect.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.connect.apply` | `data-testid="leumitdb.connect.primary"` |
| `leumitdb.connect.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.connect.select` | `data-testid="leumitdb.connect.details"` |
| `leumitdb.connect.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.connect.cancel` | `data-testid="leumitdb.connect.cancel"` |
| `leumitdb.connect.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.connect.submit` | `data-testid="leumitdb.connect.submit"` |
| `leumitdb.connect.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.connect.error"; role="alert"` |
| `leumitdb.connect.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.connect.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/connections/connect.md` plus row `IRT-006` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-006`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/ibmi-connection-profiles` | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/operation-overlays` | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]; source spec [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]] | requirements input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ActiveRuntimeConnectionView.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectionProfileView.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/CreateConnectionProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ErrorResponse.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/UpdateConnectionProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml]] | OpenAPI input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/commands/connection-profile.commands.yaml]] | command catalog input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-missing-password.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-with-custom-port.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/view-leaks-password.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/active-runtime-connection.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/connect-profile-request.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/create-prod.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/profile-view.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/update-default-schema.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/contract-test-notes]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/executable-checks]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/gap-closure-tests]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| GF-IRT-006-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ErrorResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-006 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/UpdateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-009 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-010 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-006-011 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
