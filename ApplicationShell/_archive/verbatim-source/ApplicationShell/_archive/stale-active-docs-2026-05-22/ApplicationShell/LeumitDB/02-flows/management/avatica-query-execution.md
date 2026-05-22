---
id: leumitdb-avatica-query-execution-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
  - ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
  - ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md
  - ApplicationShell/LeumitDB/02-flows/resources/guides/avatica-login-query-flow-guide.md
testingDeps:
  - embedded Avatica server running
  - published virtual database exists
  - real IBM i backend reachable for query path
---

# Avatica Query Execution Flow

## E2E Name

`avatica-query-routes-through-selected-profile`

## Seed State

```text
open Avatica JDBC connection:
  URL path: /avatica/claims/PROD
  LeumitDB user: asaf
  IBM i profile: asaf/PROD
published virtual database claims exposes table BILLING.CLAIMS
IBM i fixture returns 2 rows for BILLING.CLAIMS
```

## Happy Path

1. JDBC client opens connection to `/avatica/claims/PROD`.
2. JDBC client executes:

```sql
select CLAIM_ID, STATUS from BILLING.CLAIMS fetch first 2 rows only
```

3. Avatica receives SQL request.
4. Avatica delegates to Calcite.
5. Calcite resolves `BILLING.CLAIMS` from published virtual database `claims`.
6. Table adapter reads Avatica route context for `asaf`, `claims`, `PROD`.
7. Backend opens or reuses direct JT400 JDBC connection using profile `asaf/PROD`.
8. Backend queries IBM i.
9. Rows return through Calcite and Avatica.
10. JDBC client receives result set.

## Expected Result

```text
columns: CLAIM_ID, STATUS
row count: 2
```

## Backend Assertions

```text
IBM i username/password come from profile asaf/PROD
compiled model does not provide IBM i username/password
compiled model does not bind BILLING.CLAIMS to PROD
```

## Rejection Cases

SQL references missing object:

```text
Calcite rejects query with object-not-found error.
IBM i query is not executed.
```

IBM i connection fails after Avatica connection opened:

```text
query fails with backend IBM i connection error
Avatica connection remains usable for retry unless client closes it
```

## Resources

- [[ApplicationShell/LeumitDB/02-flows/resources/guides/avatica-login-query-flow-guide]]

## Purpose

Define the user/system behavior for Avatica Query Execution Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]
- [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md|avatica-server]]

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
Task row: `IRT-012`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.avatica.query.execution.open` | Avatica Query Execution Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.avatica.query.execution.open` | `data-testid="leumitdb.avatica.query.execution.open"; aria-label="Open Avatica Query Execution Flow"` |
| `leumitdb.avatica.query.execution.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.avatica.query.execution.refresh` | `data-testid="leumitdb.avatica.query.execution.refresh"` |
| `leumitdb.avatica.query.execution.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.avatica.query.execution.filter.local` | `data-testid="leumitdb.avatica.query.execution.search"` |
| `leumitdb.avatica.query.execution.list` | Avatica Query Execution Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.avatica.query.execution.select` | `data-testid="leumitdb.avatica.query.execution.list"; role="tree" or role="table"` |
| `leumitdb.avatica.query.execution.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.avatica.query.execution.apply` | `data-testid="leumitdb.avatica.query.execution.primary"` |
| `leumitdb.avatica.query.execution.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.avatica.query.execution.select` | `data-testid="leumitdb.avatica.query.execution.details"` |
| `leumitdb.avatica.query.execution.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.avatica.query.execution.cancel` | `data-testid="leumitdb.avatica.query.execution.cancel"` |
| `leumitdb.avatica.query.execution.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.avatica.query.execution.submit` | `data-testid="leumitdb.avatica.query.execution.submit"` |
| `leumitdb.avatica.query.execution.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.avatica.query.execution.error"; role="alert"` |
| `leumitdb.avatica.query.execution.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.avatica.query.execution.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution.md` plus row `IRT-012` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-012`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/avatica-user-connection` | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/requirements]] | requirements input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/schemas/AvaticaJdbcConnection.schema.json]] | schema input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml]] | fixture/example input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/executable-checks]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-012-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-012-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
