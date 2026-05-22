---
id: leumitdb-avatica-server
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
- ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md
- ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
- ApplicationShell/LeumitDB/06-backend/avatica-server/resources/guides/server-lifecycle-guide.md
- ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples.md
testingDeps:
- published virtual database fixture
- LeumitDB user store
- saved IBM i profile owned by that LeumitDB user
---

# Avatica Server

LeumitDB runs an embedded Avatica HTTP server inside the Spring Boot process.

The Avatica endpoint is:

```text
/avatica/{virtualDatabaseId}/{connectionProfileName}
```

The endpoint exposes published virtual databases to external JDBC clients.

It does not expose:

- authoring drafts;
- proposed change groups;
- management screens;
- manual saved states;
- IBM i connection profile passwords;
- uncompiled virtual database changes.

Operations:

```text
start Avatica server
stop Avatica server
show Avatica status
show JDBC URL examples
```

Status:

```ts
type AvaticaStatus = {
  running: boolean
  baseUrl: string
  publishedVirtualDatabases: string[]
  connectionProfiles: string[]
}
```

Do not expose IBM i passwords in status.

## Session opening

```text
Avatica HTTP request
  -> parse /avatica/{virtualDatabaseId}/{connectionProfileName}
  -> authenticate LeumitDB username/password
  -> reject disabled LeumitDB user
  -> check USE on virtualDatabaseId
  -> resolve published compiled artifact by virtualDatabaseId
  -> resolve connectionProfileName for authenticated user
  -> verify selected IBM i profile belongs to authenticated user
  -> load IBM i username/password from that profile
  -> open Calcite runtime context pinned to user + compiled artifact + profile UUID
```

Rules:

- `connectionProfileName` is scoped to the authenticated LeumitDB user.
- No request may select another user's IBM i profile.
- The URL and status APIs never carry IBM i username/password.
- The URL examples use LeumitDB username/password only; non-password auth examples from imported Avatica notes are not adopted.
- User-facing URL examples prefer JDBC `Properties` for `avatica_user` and `avatica_password`; all-in-one URLs with `avatica_password` are discouraged scrubbed fixtures only.
- Source binding UUID properties from imported Avatica notes are not part of current LeumitDB URL contract.


## Object access interaction

- Private VDBs are queryable only by owner/admin.
- Public VDBs are queryable by any authenticated enabled user.
- Public VDB query by another user always uses the querying user's own IBM i profile.
- Compiled/runtime VDB objects inherit access from the parent VDB/version; they do not carry separate owner or visibility.
- Action checks use [[ApplicationShell/LeumitDB/04-contracts/object-permissions]].

## Publish interaction

Publishing a virtual database swaps the active compiled artifact pointer.

```text
new Avatica session -> current published artifact
existing Avatica session -> artifact pinned at session open
function pack versions -> pinned through compiled artifact
old artifact -> retained until pinned sessions close or time out
```

Stopping Avatica closes sessions. It does not delete compiled artifacts, connection profiles, users, or saved authoring data.

## Purpose

Define backend behavior for Avatica Server.

## Owner

- LeumitDB owns this spec.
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

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Backend check: validation rejects invalid input before save/apply.
- Integration/E2E check: command/API path works against real runtime dependencies where required.

## Lane E Avatica cold execution packet

### Exact Avatica package/class resources

| Resource | Exact package/class/member | LeumitDB use |
|---|---|---|
| Remote JDBC driver | `org.apache.calcite.avatica.remote.Driver` | External clients load this driver; connect string prefix is `jdbc:avatica:remote:`. |
| Client URL properties | `org.apache.calcite.avatica.BuiltInConnectionProperty.URL`, `SERIALIZATION`, `AUTHENTICATION`, `AVATICA_USER`, `AVATICA_PASSWORD` | URL points at `/avatica/{virtualDatabaseId}/{connectionProfileName}`; Avatica user/password are LeumitDB credentials. |
| Serialization enum | `org.apache.calcite.avatica.remote.Driver.Serialization.JSON` / `PROTOBUF` | Backend default is `PROTOBUF`; JSON can be enabled only as explicit config/testing option. |
| Authentication enum | `org.apache.calcite.avatica.remote.AuthenticationType.BASIC` | Client sends LeumitDB username/password as HTTP Basic via `avatica_user`/`avatica_password`. |
| Server lifecycle | `org.apache.calcite.avatica.server.HttpServer.Builder`, `withPort(int)`, `withHandler(AvaticaHandler)`, `start()`, `stop()`, `getPort()` | Embedded backend server lifecycle controlled by LeumitDB operations. |
| Handler factory | `org.apache.calcite.avatica.server.HandlerFactory#getHandler(Service, Driver.Serialization)` | Builds the Avatica protocol handler before LeumitDB authentication wrapping. |
| Local service | `org.apache.calcite.avatica.remote.LocalService(Meta)` | Bridges HTTP requests to LeumitDB `Meta`. |
| Meta bridge | `org.apache.calcite.avatica.Meta` or `org.apache.calcite.avatica.jdbc.JdbcMeta` subclass/delegate | Routes open/prepare/execute/metadata calls into Calcite runtime. |
| Server configuration | `org.apache.calcite.avatica.server.AvaticaServerConfiguration` | Use only where helpful for request principal/impersonation metadata; LeumitDB authentication remains backed by the LeumitDB user store. |

Signature verification is represented by the local curated Avatica resource notes linked from this spec.

### JDBC URL and login contract

Canonical URL shape:

```text
jdbc:avatica:remote:url=http://{host}:{port}/avatica/{virtualDatabaseId}/{connectionProfileName};serialization=PROTOBUF;authentication=BASIC
```

Preferred credential properties:

```properties
avatica_user={leumitDbUsername}
avatica_password={leumitDbPassword}
```

Equivalent all-in-one URL examples with `;avatica_user=...;avatica_password=...` are discouraged and may appear only in scrubbed local smoke fixtures with placeholders. Examples, generated copy text, and logs must prefer property-based credentials to avoid secrets in copied URLs.

Rules:

- `virtualDatabaseId` selects a published compiled virtual database.
- `connectionProfileName` selects an IBM i connection profile owned by the authenticated LeumitDB user.
- `avatica_user`/`avatica_password` are LeumitDB credentials only.
- IBM i username/password are loaded from the selected per-user profile after Avatica login succeeds.
- Frontend active connection state does not affect Avatica URL routing.
- Status and operation logs never print Avatica passwords or IBM i passwords.
- Source binding UUID properties and non-password auth properties are rejected in current LeumitDB scope.

### Avatica package/class/file map

| Java package | File | Responsibility |
|---|---|---|
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaProperties.java` | Spring config: bind host/port/base path/serialization/TLS/auth settings. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaServer.java` | Owns `HttpServer` lifecycle: build, start, stop, status. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaHandlerFactory.java` | Creates `LocalService`, Avatica handler, and LeumitDB auth wrapper. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/LeumitDbAuthenticatingAvaticaHandler.java` | Wraps Avatica handler; validates HTTP Basic credentials against LeumitDB user service; rejects unauthenticated requests before `Meta`. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/LeumitDbJdbcMeta.java` | Implements/delegates Avatica `Meta`; creates Calcite runtime per connection/request. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/AvaticaRequestContext.java` | LeumitDB principal + path-selected virtual database/profile. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/AvaticaUrlPathParser.java` | Parses `/avatica/{virtualDatabaseId}/{connectionProfileName}` and rejects missing/extra segments. |
| `com.leumitdb.avatica` | `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/AvaticaStatusService.java` | Reports running state, base URL, published virtual database ids, and profile names visible to current user; no secrets. |
| `com.leumitdb.access` | `ApplicationShell/backend/src/main/java/com/leumitdb/access/LeumitDbUserAuthenticator.java` | Verifies LeumitDB username/password and disabled-user gate for Avatica. |

### Server lifecycle algorithm

```text
start command
  load LeumitDbAvaticaProperties
  create LeumitDbJdbcMeta with CalciteRuntimeFactory
  create LocalService(meta)
  create HandlerFactory.getHandler(service, PROTOBUF)
  wrap handler with LeumitDbAuthenticatingAvaticaHandler
  build HttpServer.Builder.newBuilder().withPort(port).withHandler(wrappedHandler).build()
  start server
  report actual port/base URL

stop command
  call HttpServer.stop()
  clear in-memory server handle
  keep published models and profiles unchanged
```

### No-mock smoke checks

| Check | Required assertion |
|---|---|
| start server | `HttpServer.start()` returns and status reports running with actual port. |
| unauthenticated request | HTTP/JDBC request without `avatica_user`/`avatica_password` is rejected before profile lookup. |
| bad LeumitDB password | request rejected; no IBM i connection attempt. |
| unknown profile for authenticated user | request fails with profile-not-found; no fallback to another user's profile. |
| valid login/profile/query | Avatica connection opens and smoke query executes through Calcite runtime. |
| status response | published IDs/profile names only; no Avatica or IBM i passwords. |

Fixture examples: [[ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples]].

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-098`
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
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `leumitdb.backend` and node `spec`. |
| ActivityBar item | `leumitdb.backend` labelled `LeumitDB`. |
| ExplorerPane group/node | Group `Backend`; node id `leumitdb.backend.spec` labelled `Avatica Server`. |
| EditorArea surface id | `leumitdb.spec.surface`. |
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
| `leumitdb.spec.open` | Avatica Server | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Avatica Server"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Avatica Server list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md` plus row `IRT-098` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-098`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/object-permissions` | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]]; source spec [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/requirements]] | requirements input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/schemas/object-permission.schema.json]] | schema input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/examples/invalid-extra-action.json]] | fixture/example input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/examples/valid-public-vdb-other-user.json]] | fixture/example input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/tests/contract-tests]] | contract test input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/tests/executable-checks]] | contract test input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions/tests/gap-closure-tests]] | contract test input for `LeumitDB/object-permissions` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-098-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/LeumitAction.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-098-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/ObjectPermissionDto.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-098-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/objectpermissions/Visibility.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-098-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/object-permissions/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions/spec]] | [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
