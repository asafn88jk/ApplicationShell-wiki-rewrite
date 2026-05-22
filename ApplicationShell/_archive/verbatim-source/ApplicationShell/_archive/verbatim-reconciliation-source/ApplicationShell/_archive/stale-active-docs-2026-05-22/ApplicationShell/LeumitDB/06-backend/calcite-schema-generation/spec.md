---
id: leumitdb-calcite-schema-generation
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/namespace-mapping.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping.md
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc.md
- ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory.md
- ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/resources/guides/schema-generation-guide.md
testingDeps:
- virtual database authoring data persisted
- L0 metadata catalog implemented
- Calcite runtime test harness available
---

# Calcite Schema Generation

Compile command generates Calcite schema output from saved virtual database authoring data.

## Purpose

Define how saved LeumitDB virtual database authoring data and imported L0 metadata compile into a Calcite-facing virtual catalog model.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]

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

## Implementation details

- Compile reads saved virtual database authoring data plus L0 metadata from the global metadata set.
- Compile emits an internal virtual catalog model consumed by Calcite runtime and optionally serialized as a diagnostic artifact.
- Runtime uses programmatic Calcite schema/table construction. Generated JSON model files are diagnostic/demo artifacts, not the primary runtime mechanism.
- L0 access paths map to index/collation metadata where useful. They do not become selectable tables.
- Manual relationships and formal imported FK constraints both map to relationship metadata, but their origins remain distinguishable in saved data.

## Calcite mapping details

| Source concept | Backend model | Calcite construct |
|---|---|---|
| virtual database | `VirtualCatalog` | root catalog / Avatica connection property |
| schema namespace / area | `VirtualSchema` | `Schema` under `SchemaPlus` |
| raw imported base/derived relation | `VirtualTable` | `Table` |
| authored projection/view | `VirtualTable` or view model | `Table` / SQL view expansion depending on implementation |
| visible output field | `VirtualColumn` | `RelDataTypeField` |
| formal primary/unique key | `VirtualKey` | `Statistic.getKeys()` and Avatica metadata |
| formal/imported/manual FK | `VirtualReference` | referential metadata and Avatica metadata |
| access path key tuple | `VirtualIndex` | `RelCollation` and `getIndexInfo` metadata |
| scalar transform | `VirtualFunction` | Calcite function/operator registration |


## Mermaid: L0 to Calcite schema mapping process

This is the compile-time mapping from persisted authoring data and the global L0 metadata pool to the immutable model used by Calcite runtime.

```mermaid
flowchart TD
    A[Saved virtual database authoring data] --> B[VirtualDatabaseCompiler input]
    L0[Global L0 metadata pool<br/>objects by UUID<br/>columns by UUID<br/>key tuples<br/>L0 relationships] --> B

    B --> C[Resolve virtual schemas]
    C --> D[Resolve selected L0 tables/views by UUID]
    D --> E[Build VirtualTable per table/view]
    D --> F[Build VirtualColumn list in output order]
    D --> G[Build VirtualKey from PK/UK and key tuples]
    D --> H[Build VirtualReference from formal FK and authored L0 relationships]
    D --> I[Build VirtualIndex from access-path key tuples]

    F --> J[Map SQL-visible types to Calcite RelDataType]
    G --> K[Map keys to Statistic.getKeys]
    H --> L[Map relationships to Statistic.getReferentialConstraints]
    I --> M[Map key tuples to Statistic.getCollations / getIndexInfo metadata]

    E --> N[CompiledVirtualDatabase]
    J --> N
    K --> N
    L --> N
    M --> N

    N --> O[Published compiled model]
    O --> P[Runtime opens Calcite connection]
    P --> Q[SchemaPlus.add schema]
    Q --> R[LeumitDbSchema exposes table names and tables]
    R --> S[LeumitDbTable exposes row type, statistic, and scan]
    S --> T[Avatica metadata and query planning]
```

Rules shown by the diagram:

- L0 objects and columns are resolved by UUID before compile.
- SQL names become Calcite-visible names, not persisted references.
- Access paths become key/index/collation metadata; they do not become selectable tables.
- Relationships become referential metadata; there is no separate FK set exposed to Calcite users.
- Compiled models do not contain IBM i or Avatica credentials.

## Mermaid: compile and runtime sequence

```mermaid
sequenceDiagram
    autonumber
    participant Cmd as compileVirtualDatabase command
    participant Compiler as VirtualDatabaseCompiler
    participant VdbStore as Virtual DB authoring store
    participant L0Store as Global L0 metadata store
    participant TypeMap as LeumitDbTypeMapper
    participant Stats as LeumitDbStatisticFactory
    participant ModelStore as Compiled model store
    participant Runtime as Avatica/Calcite runtime
    participant Calcite as CalciteConnection root SchemaPlus

    Cmd->>Compiler: compile(virtualDatabaseId)
    Compiler->>VdbStore: load virtual database, schemas, SQL objects, field mappings, relationships
    Compiler->>L0Store: load referenced L0 objects, columns, key tuples, formal FK facts
    Compiler->>Compiler: resolve UUID references and build VirtualSchema / VirtualTable / VirtualColumn
    Compiler->>TypeMap: map each SQL-visible type to RelDataType recipe
    TypeMap-->>Compiler: column type recipe per field
    Compiler->>Stats: build keys, references, collations from key tuples and relationships
    Stats-->>Compiler: Statistic recipe per table
    Compiler->>ModelStore: save immutable CompiledVirtualDatabase without credentials

    Runtime->>ModelStore: load published compiled model for Avatica route
    Runtime->>Calcite: rootSchema.add(schemaName, LeumitDbSchema)
    Calcite->>Runtime: table lookup and row type/statistic calls
    Runtime-->>Calcite: LeumitDbTable row types, statistics, and source-backed scan surface
```

## Mermaid: object-level mapping

```mermaid
flowchart LR
    subgraph L0[Global L0 metadata]
      O[L0 object<br/>table/view UUID]
      C[L0 columns<br/>column UUIDs]
      K[Key tuples<br/>ordered column refs]
      R[L0 relationships<br/>source/target UUID refs]
    end

    subgraph Compiled[Compiled model]
      VT[VirtualTable]
      VC[VirtualColumn]
      VK[VirtualKey]
      VR[VirtualReference]
      VI[VirtualIndex]
    end

    subgraph Calcite[Calcite runtime]
      S[Schema / SchemaPlus]
      T[Table]
      RT[RelDataType fields]
      ST[Statistic keys / references / collations]
      SCAN[ProjectableFilterableTable scan]
    end

    O --> VT --> T
    C --> VC --> RT
    K --> VK --> ST
    K --> VI --> ST
    R --> VR --> ST
    VT --> S
    T --> SCAN
```

## Lane E cold execution packet

This packet is executable once `ApplicationShell/backend` exists. It assumes no rediscovery of Calcite seams and preserves the current credential model: compiled models never carry IBM i usernames/passwords, and Avatica/profile selection is runtime-only.

### Exact Calcite package/class resources

| Resource | Exact package/class/member | LeumitDB use |
|---|---|---|
| Schema factory seam | `org.apache.calcite.schema.SchemaFactory#create(SchemaPlus parentSchema, String name, Map<String, Object> operand)` | `LeumitDbSchemaFactory` creates one `LeumitDbSchema` per compiled virtual schema. Operand keys are model identifiers only: `virtualDatabaseId`, `schemaName`, optional `compiledModelRef`. Do not put IBM i profile data or passwords in operands. |
| Root/mutable schema seam | `org.apache.calcite.schema.SchemaPlus` with `add(String, Schema)`, `add(String, Table)`, `getName()` | `CalciteRuntimeFactory` unwraps `CalciteConnection`, gets `getRootSchema()`, and registers published schemas/tables programmatically. |
| Schema lookup seam | `org.apache.calcite.schema.Schema` with `tables()`, deprecated-compatible `getTable(String)`, `getTableNames()`, `subSchemas()` | `LeumitDbSchema` exposes deterministic table/subschema lookup from the immutable compiled catalog. |
| Table metadata seam | `org.apache.calcite.schema.Table#getRowType(RelDataTypeFactory)`, `getStatistic()`, `getJdbcTableType()` | Every compiled relation returns a struct row type, table kind, keys, references, and collation/index hints. |
| Scan seam | `org.apache.calcite.schema.ProjectableFilterableTable#scan(DataContext root, List<RexNode> filters, int[] projects)` | Source-backed tables push down accepted projections/filters to IBM i SQL and leave unsupported filters in the mutable list for Calcite. |
| Type factory seam | `org.apache.calcite.rel.type.RelDataTypeFactory#createSqlType(...)`, `createTypeWithNullability(...)`, `builder()`/`FieldInfoBuilder` | `LeumitDbTypeMapper` builds column and row types only through the factory supplied by Calcite. |
| Type enum seam | `org.apache.calcite.sql.type.SqlTypeName` | L0 SQL/JDBC metadata maps to Calcite type names; unknown mappings produce compile diagnostics instead of silent `ANY` unless explicitly waived. |
| Statistics seam | `org.apache.calcite.schema.Statistic#getKeys()`, `getReferentialConstraints()`, `getCollations()`, `getRowCount()` | Access paths, formal constraints, and manual overlays are exposed to the planner and to Avatica metadata generation. |

Signature verification is represented by the local curated Calcite/Avatica resource notes linked from this spec.

### Compiled model requirements

The compiler emits a `CompiledVirtualDatabase` JSON-compatible model with these required top-level fields:

| Field | Required value |
|---|---|
| `modelVersion` | semantic fixture/version string, initially `leumitdb.calcite.v1` |
| `virtualDatabaseId` | published catalog id used by Avatica URL path |
| `defaultSchema` | first schema for examples and tools that need an initial schema |
| `schemas[]` | immutable schema/table/column metadata compiled from saved authoring state + L0 catalog |
| `sourceRefs` | source library/object/column/access-path ids for diagnostics and lineage |
| `credentialPolicy.containsIbmiCredentials` | always `false` |
| `credentialPolicy.connectionProfileBinding` | always `runtime-only` |
| `diagnostics[]` | compile warnings/errors with validation issue targets |

### RelDataTypeFactory mapping packet

| L0/JDBC source | Calcite mapping | Required behavior |
|---|---|---|
| `CHAR`, fixed text | `createSqlType(SqlTypeName.CHAR, length)` | Preserve length and nullable flag. |
| `VARCHAR`, variable text | `createSqlType(SqlTypeName.VARCHAR, length)` | Preserve length; record CCSID/bidi caveats in metadata. |
| `CLOB`, large text | `createSqlType(SqlTypeName.VARCHAR, effectiveLength)` or adapter-specific large-object policy | Mark `largeObject=true`; do not silently truncate. |
| `BINARY`, `VARBINARY`, `BLOB` | `SqlTypeName.BINARY` / `VARBINARY` with length policy | Mark large binary values and require diagnostics if length exceeds supported envelope. |
| `DECIMAL`, `NUMERIC`, packed/zoned decimal surfaced as SQL numeric | `createSqlType(SqlTypeName.DECIMAL, precision, scale)` | Precision/scale are mandatory. |
| `SMALLINT`, `INTEGER`, `BIGINT` | matching integer `SqlTypeName` | Preserve nullability. |
| `REAL`, `FLOAT`, `DOUBLE` | `SqlTypeName.REAL`, `FLOAT`, or `DOUBLE` | Prefer JDBC metadata over DDS-only hints. |
| `DATE`, `TIME`, `TIMESTAMP` | `SqlTypeName.DATE`, `TIME`, `TIMESTAMP` | Preserve fractional timestamp precision where metadata supplies it. |
| `BOOLEAN` | `SqlTypeName.BOOLEAN` | Only when SQL-visible metadata reports boolean semantics. |
| unsupported/special (`XML`, `DECFLOAT`, `ROWID`, unknown) | explicit caveat mapping or diagnostic | Compile emits warning/error; no unreviewed silent fallback. |

The mapper wraps every scalar type with `createTypeWithNullability(type, column.nullable())`, then adds fields with `RelDataTypeFactory.builder()` in compiled column ordinal order.

### Compiler package/class/file map

| Java package | File | Responsibility |
|---|---|---|
| `com.leumitdb.vdb.compile` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/compile/VirtualDatabaseCompiler.java` | Orchestrates validation, L0 lookup, authored overlay merge, type mapping, diagnostics, and compiled model output. |
| `com.leumitdb.vdb.compile` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/compile/CompiledModelSerializer.java` | Writes/reads compiled JSON fixtures/artifacts without credentials. |
| `com.leumitdb.vdb.compile` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/compile/CompileDiagnosticMapper.java` | Maps compiler diagnostics to validation issue targets. |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/CompiledVirtualDatabase.java` | Immutable compiled catalog root. |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualSchema.java` | Immutable schema namespace with SQL-safe name and source refs. |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualTable.java` | Immutable table/view relation metadata, table kind, source relation refs. |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualColumn.java` | Immutable output column metadata with JDBC/source/Calcite type facts. |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualIndex.java` | Access-path/index tuple used for collations and `getIndexInfo`. |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualKey.java` | Primary/unique key metadata with origin (`formal`, `accessPath`, `manual`). |
| `com.leumitdb.calcite.model` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualReference.java` | FK/reference metadata with origin and validation status. |
| `com.leumitdb.calcite.type` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/type/LeumitDbTypeMapper.java` | Maps compiled column type facts to `RelDataType`. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbSchemaFactory.java` | Calcite `SchemaFactory` entrypoint for JSON/demo and programmatic registration. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbSchema.java` | Calcite `Schema` backed by a `VirtualSchema`. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbTable.java` | Calcite `Table` + source-backed scan surface. |
| `com.leumitdb.calcite.schema` | `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbStatisticFactory.java` | Builds `Statistic` instances from keys/references/indexes. |

## Target implementation files

| Target file | Purpose | Status |
|---|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualCatalog.java` | compiled catalog model | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualSchema.java` | compiled schema model | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualTable.java` | compiled table/view model | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/model/VirtualColumn.java` | compiled column model | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/type/LeumitDbTypeMapper.java` | L0/virtual type to Calcite `RelDataType` | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbSchemaFactory.java` | Calcite `SchemaFactory` | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbSchema.java` | Calcite `Schema` implementation | planned |
| `ApplicationShell/backend/src/main/java/com/leumitdb/calcite/schema/LeumitDbTable.java` | Calcite `Table` implementation | planned |
| `ApplicationShell/backend/src/test/java/com/leumitdb/calcite/schema/LeumitDbTypeMapperTest.java` | exact type mapping tests | planned |

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/namespace-mapping]] | catalog/schema/table naming policy | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/l0-l1-to-calcite-mapping]] | SchemaFactory/Table/Statistic sketches | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/relationships-to-calcite-jdbc]] | FK/reference metadata mapping | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/ibmi/sql-visible/type-mapping-caveats]] | SQL-visible type policy | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-factory]] | Calcite schema factory seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema]] | Calcite schema lookup seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/schema-plus]] | Calcite root/mutable schema seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/table]] | Calcite table row type/statistics seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/projectable-filterable-table]] | scan/projection/filter seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/statistic]] | keys/FKs/collations seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/rel-data-type-factory]] | Calcite type factory seam | curated |
| [[ApplicationShell/LeumitDB/06-backend/resources/libraries/calcite/api/sql-type-name]] | Calcite type-name enum seam | curated |

## Related specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]
- [[ApplicationShell/LeumitDB/03-architecture/virtual-database-server]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]

## Code examples

```java
public final class LeumitDbTypeMapper {
    public RelDataType toRelDataType(RelDataTypeFactory factory, VirtualColumn column) {
        return switch (column.calciteTypeName()) {
            case "CHAR" -> factory.createSqlType(SqlTypeName.CHAR, column.length());
            case "VARCHAR" -> factory.createSqlType(SqlTypeName.VARCHAR, column.length());
            case "DECIMAL" -> factory.createSqlType(SqlTypeName.DECIMAL, column.precision(), column.scale());
            case "INTEGER" -> factory.createSqlType(SqlTypeName.INTEGER);
            case "BIGINT" -> factory.createSqlType(SqlTypeName.BIGINT);
            case "BOOLEAN" -> factory.createSqlType(SqlTypeName.BOOLEAN);
            case "DATE" -> factory.createSqlType(SqlTypeName.DATE);
            case "TIME" -> factory.createSqlType(SqlTypeName.TIME);
            case "TIMESTAMP" -> factory.createSqlType(SqlTypeName.TIMESTAMP);
            default -> factory.createSqlType(SqlTypeName.ANY);
        };
    }
}
```

## Testing details

| Check | Type | Requires |
|---|---|---|
| compiled fixture JSON has `credentialPolicy.containsIbmiCredentials=false` and no password-like keys | backend unit | [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json]] |
| L0 relation compiles to Calcite table row type through `RelDataTypeFactory` | backend unit | virtual catalog compiler + fixture model |
| access path key tuple maps to index/collation metadata | backend unit | compiled `VirtualIndex` fixture |
| formal FK and manual FK relationship both emit reference metadata | backend unit | relationship fixtures |
| compiled schema can answer Avatica metadata query | integration/no-mock | Calcite runtime + Avatica server |
| implementation smoke compiles the fixture and runs the Lane E query | no-mock smoke | [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql]] |

## Open decisions

- Exact special type policies for `XML`, `DECFLOAT`, and `ROWID` remain open, but implementation must emit diagnostics until the policy is fixed.
- Whether compiled JSON artifacts are persisted or only downloadable diagnostics is still a product decision; runtime must support loading the immutable compiled model either way.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-101`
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
| ExplorerPane group/node | Group `Backend`; node id `leumitdb.backend.spec` labelled `Calcite Schema Generation`. |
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
| `leumitdb.spec.open` | Calcite Schema Generation | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Calcite Schema Generation"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Calcite Schema Generation list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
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
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md` plus row `IRT-101` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-101`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/avatica-url-contract` | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/validation-issues` | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]; source spec [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]] | requirements input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/schemas/AvaticaUrlParts.schema.json]] | schema input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/examples/valid/claims-prod-parts.json]] | fixture/example input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/executable-checks]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-url-contract` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/requirements]] | requirements input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] | schema input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]] | schema input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/invalid-target-kind.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-code-range-issue.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-table-cell-warning.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/contract-tests]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/executable-checks]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/gap-closure-tests]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-101-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticaurlcontract/AvaticaUrlParts.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-101-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-101-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-101-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-101-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
