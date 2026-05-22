---
id: leumitdb-avatica-jdbc-connect-flow
status: draft
kind: flow
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md
  - ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
  - ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md
  - ApplicationShell/LeumitDB/02-flows/resources/guides/avatica-login-query-flow-guide.md
testingDeps:
  - embedded Avatica server running
  - published virtual database exists
  - connection profile exists
  - JDBC client can reach Avatica endpoint
---

# Avatica JDBC Connect Flow

## E2E Name

`avatica-connect-published-vdb-profile-basic-auth`

## Seed State

```text
LeumitDB user: asaf / <LEUMITDB_PASSWORD> / enabled
IBM i profile PROD exists for asaf
published virtual database: claims
Avatica server running on port 8765
```

## User-Facing URL

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=<LEUMITDB_PASSWORD>
```

Meaning:

```text
claims -> published virtual database id
PROD -> IBM i connection profile name owned by asaf
asaf / <LEUMITDB_PASSWORD> -> LeumitDB username/password supplied by the client at connection time; examples must use placeholders only
```

Credential example rule:

```text
User-facing docs, fixtures, screenshots, logs, and generated URL builders must use `<LEUMITDB_PASSWORD>` or another explicit placeholder. They must not embed literal sample passwords, real LeumitDB passwords, IBM i usernames, or IBM i passwords.
```

## Happy Path

1. External JDBC client loads `org.apache.calcite.avatica.remote.Driver`.
2. Client opens the JDBC URL above.
3. Avatica HTTP request reaches `/avatica/claims/PROD`.
4. Backend authenticates `asaf` / supplied LeumitDB password as LeumitDB user.
5. Backend loads published virtual database `claims`.
6. Backend loads IBM i connection profile `PROD` owned by `asaf`.
7. Backend creates Calcite connection for `claims` using profile `PROD` as runtime profile.
8. JDBC connection opens.

## UI Assertions In Management Activity

```text
Avatica server status is Running
published virtual database claims is listed
profile PROD is available in URL builder
copy URL button copies URL containing /avatica/claims/PROD
URL text contains avatica_user sample value or selected username
URL text does not contain IBM i username
URL text does not contain IBM i password
```

## Rejection Cases

Bad LeumitDB password:

```text
JDBC connection fails with invalid Avatica username/password.
No IBM i connection opens.
```

Profile not owned by user:

```text
User mira connects to /avatica/claims/PROD.
If PROD belongs only to asaf, connection is rejected.
```

Unpublished virtual database:

```text
Connection to /avatica/draftdb/PROD is rejected when draftdb is not published.
```

## User-Facing Connection Strings

See [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md]].

## Resources

- [[ApplicationShell/LeumitDB/02-flows/resources/guides/avatica-login-query-flow-guide]]

## Purpose

Define the user/system behavior for Avatica JDBC Connect Flow so it can be implemented and tested without inventing missing steps.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Shell store carries navigation, selection, layout, panel, and overlay state.
- Server state cache carries loaded data and command results.
- Backend saved data changes only at the apply/save step defined by the flow.
- Operation state carries progress/logs for blocking work.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]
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
Task row: `IRT-011`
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
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `management.activity` and node `avatica.jdbc.connect`. |
| ActivityBar item | `management.activity` labelled `Management`. |
| ExplorerPane group/node | Group `Administration`; node id `management.activity.avatica.jdbc.connect` labelled `Avatica JDBC Connect Flow`. |
| EditorArea surface id | `leumitdb.avatica.jdbc.connect.surface`. |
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
| `leumitdb.avatica.jdbc.connect.open` | Avatica JDBC Connect Flow | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.avatica.jdbc.connect.open` | `data-testid="leumitdb.avatica.jdbc.connect.open"; aria-label="Open Avatica JDBC Connect Flow"` |
| `leumitdb.avatica.jdbc.connect.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.avatica.jdbc.connect.refresh` | `data-testid="leumitdb.avatica.jdbc.connect.refresh"` |
| `leumitdb.avatica.jdbc.connect.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.avatica.jdbc.connect.filter.local` | `data-testid="leumitdb.avatica.jdbc.connect.search"` |
| `leumitdb.avatica.jdbc.connect.list` | Avatica JDBC Connect Flow list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.avatica.jdbc.connect.select` | `data-testid="leumitdb.avatica.jdbc.connect.list"; role="tree" or role="table"` |
| `leumitdb.avatica.jdbc.connect.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.avatica.jdbc.connect.apply` | `data-testid="leumitdb.avatica.jdbc.connect.primary"` |
| `leumitdb.avatica.jdbc.connect.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.avatica.jdbc.connect.select` | `data-testid="leumitdb.avatica.jdbc.connect.details"` |
| `leumitdb.avatica.jdbc.connect.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.avatica.jdbc.connect.cancel` | `data-testid="leumitdb.avatica.jdbc.connect.cancel"` |
| `leumitdb.avatica.jdbc.connect.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.avatica.jdbc.connect.submit` | `data-testid="leumitdb.avatica.jdbc.connect.submit"` |
| `leumitdb.avatica.jdbc.connect.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.avatica.jdbc.connect.error"; role="alert"` |
| `leumitdb.avatica.jdbc.connect.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.avatica.jdbc.connect.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect.md` plus row `IRT-011` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-011`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-001-leumitdb-product-flow-architecture/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/avatica-url-contract` | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/avatica-user-connection` | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]] | requirements input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/schemas/AvaticaUrlParts.schema.json]] | schema input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/valid/claims-prod-parts.json]] | fixture/example input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/executable-checks]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/requirements]] | requirements input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/schemas/AvaticaJdbcConnection.schema.json]] | schema input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml]] | fixture/example input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/executable-checks]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-011-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-011-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-011-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-011-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
