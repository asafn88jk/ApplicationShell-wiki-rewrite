---
id: leumitdb-calcite-runtime
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md
- ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name.md
- ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/calcite-query-router.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/guides/query-runtime-guide.md
testingDeps:
- Avatica server implemented
- published virtual database available
- saved connection profile with IBM i credentials available
- reachable IBM i test server/profile available
---

# Calcite Runtime

Calcite runs inside the LeumitDB Spring application.

Calcite uses the published virtual database model.

Calcite exposes SQL-visible schemas, tables, views, columns, and functions that belong to the selected published virtual database.

Calcite table adapters use the IBM i connection profile selected by the Avatica URL.

Compiled Calcite models do not include IBM i username/password.

Compiled Calcite models do not bind individual objects to IBM i connection profiles.

Query flow:

```text
Avatica receives SQL request.
Avatica delegates to Calcite.
Calcite resolves SQL objects from the selected published virtual database.
When a source-backed object is scanned, the table adapter asks runtime context for selected IBM i connection profile.
IBM i connection manager opens or reuses direct JT400 JDBC connection.
Rows are returned through Calcite and Avatica.
```

## Runtime construction

Current LeumitDB runtime construction is compiled-artifact-first:

```text
published compiled artifact
  -> Avatica request context
  -> owner-scoped IBM i profile resolution
  -> Calcite connection/root schema
  -> programmatic schema/table/function registration
  -> ProjectableFilterableTable scans
```

The source implementation pack recommends Calcite server DDL replay. That is useful material for the future VirtualDB product and for SQL fixture rendering, but it is not the primary LeumitDB runtime path until a separate decision changes this spec.

LeumitDB may still render read-only DDL views for users. Rendered DDL is an explanation/testing artifact; the saved compiled artifact remains the runtime input.

Runtime context:

```ts
type QueryRuntimeContext = {
  userId: string
  leumitDbUsername: string
  virtualDatabaseId: string
  virtualDatabaseVersionId: string
  connectionProfileId: string
  functionPackVersionIds: string[]
  connectionProfileName: string
}
```

This context is created per Avatica connection, session, or request depending on implementation limits.

Do not store it in the compiled model.

## Purpose

Define the in-process Calcite/Avatica runtime that serves published LeumitDB virtual databases and uses the selected per-user IBM i connection profile at query time.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md|ibmi-connection-profiles]]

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

## Access rules

Calcite runtime receives an already-authorized Avatica context. It must still keep the context pinned for the session.

Rules:

- private VDB runtime is opened only for owner/admin;
- public VDB runtime may be opened by another authenticated user;
- table scans use the selected profile owned by the current user;
- compiled model never stores IBM i credentials or a different user's profile id.

## Function registration

Calcite runtime loads function pack versions pinned by the compiled artifact before registering derived views. Active runtime classloaders are not mutated in place. Publishing a new function pack version affects a VDB only after the VDB selects that version, compiles, and publishes a new VDB artifact.

## Runtime implementation mapping

| Runtime concern | Implementation direction |
|---|---|
| Avatica client authentication | LeumitDB username/password authenticates the client to LeumitDB/Avatica |
| IBM i runtime connection | selected per-user connection profile opens direct JT400 JDBC connection |
| catalog selection | Avatica/JDBC URL selects virtual database and connection profile by name |
| Calcite schema loading | load published virtual catalog model for selected virtual database |
| table scan | `ProjectableFilterableTable` compiles filters/projects into IBM i SQL where supported |
| metadata APIs | Avatica metadata reflects published virtual catalog, keys, references, and indexes |
| credentials in compiled model | never stored in compiled model |

## Lane E runtime cold execution packet

### Exact runtime resources

| Resource | Exact package/class/member | LeumitDB use |
|---|---|---|
| Calcite JDBC connection | `org.apache.calcite.jdbc.CalciteConnection#getRootSchema()` and `getTypeFactory()` | Runtime factory opens an in-process Calcite connection, registers published schemas/tables, and sets the default schema. |
| Root schema registration | `org.apache.calcite.schema.SchemaPlus#add(String, Schema)` and `add(String, Table)` | Programmatic registration is primary. JSON model loading is fixture/demo support only. |
| Runtime scan context | `org.apache.calcite.DataContext` passed to `ProjectableFilterableTable#scan(...)` | Table adapter obtains a LeumitDB request context from a runtime context holder, never from compiled model credentials. |
| Filters/projections | `List<RexNode> filters`, `int[] projects` | Adapter removes only filters it pushed to IBM i SQL; unsupported filters remain for Calcite. `projects=null` means all columns. |
| Row output | `Enumerable<Object[]>` | Adapter returns rows in projected ordinal order with JDBC/Calcite-compatible Java values. |

### Runtime package/class/file map

| Java package | File | Responsibility |
|---|---|---|
| `com.leumitdb.calcite.runtime` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/CalciteRuntimeFactory.java` | Creates Calcite connections/root schemas for one authenticated Avatica request. |
| `com.leumitdb.calcite.runtime` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/CalciteRuntimeContext.java` | Immutable context: LeumitDB username, virtual database id, connection profile name, request id. |
| `com.leumitdb.calcite.runtime` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/CalciteRuntimeContextHolder.java` | Request/session scoped holder used by table adapters during `scan`. |
| `com.leumitdb.calcite.runtime` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/PublishedCatalogResolver.java` | Loads the published `CompiledVirtualDatabase` by `virtualDatabaseId`. |
| `com.leumitdb.calcite.runtime` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/ProfileConnectionResolver.java` | Resolves selected IBM i profile by `leumitDbUsername + connectionProfileName`. |
| `com.leumitdb.calcite.runtime` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/CalciteConnectionBuilder.java` | Opens `jdbc:calcite:` and registers schemas/tables. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbSchema.java` | Runtime `Schema` implementation backed by the compiled model. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbTable.java` | Runtime table metadata plus scan adapter. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/IbmiSqlEmitter.java` | Converts accepted projection/filter subset to parameterized IBM i SQL. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/RexFilterTranslator.java` | Converts safe `RexNode` predicates into IBM i SQL fragments and rejects unsupported expressions. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/JdbcEnumerable.java` | Streams IBM i `ResultSet` rows as Calcite `Enumerable<Object[]>`. |
| `com.leumitdb.ibmi.jdbc` | `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionFactory.java` | Opens/reuses direct JT400 JDBC using the selected profile's stored IBM i username/password. |

### Table adapter execution rules

1. `LeumitDbTable.scan(...)` reads `CalciteRuntimeContext` for the authenticated LeumitDB user and selected profile name.
2. It resolves the owner-scoped IBM i profile only after LeumitDB authentication has succeeded.
3. It builds SQL from compiled source references and accepted filters/projections using parameters; it does not concatenate user SQL literals.
4. It removes accepted `RexNode` filters from the mutable `filters` list and leaves the rest for Calcite.
5. It returns `Enumerable<Object[]>` with column order equal to `projects` or compiled table order when `projects == null`.
6. It closes result sets/statements according to enumerable lifecycle and never logs IBM i passwords.

### Runtime failure checks

| Failure | Required result |
|---|---|
| unknown `virtualDatabaseId` | Avatica connection/query fails with safe typed message; no IBM i connection attempt. |
| unknown `connectionProfileName` for user | authentication may succeed, but query/open fails with owner-scoped profile-not-found message. |
| disabled LeumitDB user | Avatica request rejected before Calcite runtime creation. |
| IBM i connection failure | operation/query error contains profile name and safe diagnostic code, never stored password. |
| unsupported filter pushdown | query still executes with remaining Calcite filter; no wrong-result shortcut. |

### No-mock smoke packet

Use the fixture model and query files:

- compiled model: [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json]]
- JDBC/login examples: [[ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples.md]]
- smoke query: [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql]]

Required smoke sequence:

```text
1. Compile fixture authoring/L0 data into the compiled model JSON.
2. Publish virtualDatabaseId=claims-prod.
3. Start embedded Avatica server.
4. Connect with org.apache.calcite.avatica.remote.Driver using LeumitDB credentials.
5. Run smoke-query.sql through Avatica.
6. Assert non-error result shape and verify logs contain no IBM i password or Avatica password.
```

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/CalciteRuntimeFactory.java` | create Calcite connection/root schema for one authenticated Avatica context | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/CalciteRuntimeContext.java` | LeumitDB user + virtual database + connection profile | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/PublishedCatalogResolver.java` | load published compiled model | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/ProfileConnectionResolver.java` | owner-scoped profile lookup and IBM i JDBC handoff | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbSchema.java` | runtime schema implementation | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbTable.java` | table metadata + `ProjectableFilterableTable` scan implementation | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/IbmiSqlEmitter.java` | parameterized IBM i SQL emission for accepted pushdown | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/RexFilterTranslator.java` | safe filter translation | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionFactory.java` | direct JT400 JDBC connection from selected profile | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/LeumitDbJdbcMeta.java` | Avatica Meta bridge to Calcite runtime | required |
| `ApplicationShell/backend/src/main/java/com/leumitdb/avatica/AvaticaRequestContext.java` | Avatica request identity/path context | required |

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design]] | Avatica runtime adaptation | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping]] | runtime Schema/Table/Statistic sketches | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory]] | Calcite schema factory seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema]] | Calcite schema lookup seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus]] | Calcite root/mutable schema seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table]] | Calcite table row type/statistics seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table]] | scan/projection/filter seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic]] | keys/FKs/collations seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory]] | Calcite type factory seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name]] | Calcite type-name enum seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/jetv3/backend-ibmi/calcite-query-router]] | current query routing reference | curated |

## Related specs

- [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md|ibmi-connection-profiles]]

## Code examples

```java
public record AvaticaRequestContext(
        String leumitDbUsername,
        String virtualDatabaseId,
        String connectionProfileName
) {}
```

## Testing details

| Check | Type | Requires |
|---|---|---|
| Avatica URL selects saved connection profile by name | integration/E2E | published virtual database + saved profile |
| Avatica user/password authenticates LeumitDB user | integration/E2E | LeumitDB user store |
| query uses IBM i credentials from selected profile | integration | reachable IBM i test profile |
| compiled model contains no IBM i password fields | backend test | compiled model artifact |

## Open decisions

- Exact Avatica server port remains product configuration.
- Request/session scoping for `AvaticaRequestContext` must be validated against Avatica connection reuse, but the context fields and owner-scoped credential rule are fixed by this packet.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-100`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | Calcite Runtime | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Calcite Runtime"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Calcite Runtime list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md` plus row `IRT-100` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-100`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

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
| GF-IRT-100-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-100-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-100-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-100-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
