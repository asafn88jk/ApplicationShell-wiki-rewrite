# Phase Plan for Implementation

This is not a cold-executable file-by-file plan. It is an implementation sequence for a later plan.

## Phase 0 — Dependency and version lock

Deliverables:

- select Calcite version
- select Avatica version compatible with Calcite
- select Java version
- lock Avatica serialization (`protobuf`)
- create version compatibility note for `RelReferentialConstraintImpl` and `Meta` method signatures

Acceptance:

- small JVM app starts Calcite connection
- Avatica remote JDBC client connects to hello table

## Phase 1 — Protocol-neutral metadata DTOs

Deliverables:

- `VirtualCatalogId`, `VirtualSchemaId`, `VirtualTableId`
- `VirtualTableMetadata`, `VirtualColumnMetadata`
- `VirtualKeyMetadata`, `VirtualReferenceMetadata`, `VirtualIndexMetadata`
- `NativeObjectRef`
- `VirtualSqlType`
- pattern matching helpers for metadata calls

Acceptance:

- DTO fixtures represent raw PF, L1 projection, PK, FK, LF index

## Phase 2 — Calcite schema/table runtime

Deliverables:

- `JetSchemaFactory`
- `JetSchema`
- `JetTable`
- `JetTypeMapper`
- `JetStatistics`
- small in-memory row provider

Acceptance:

- SQL query works over two L1 tables
- row type matches fixture metadata
- simple projection/filter path works

## Phase 3 — Field transform runtime

Deliverables:

- field expression model
- transform evaluators for packed/zoned, boolean flag, date compose, code enum, CCSID text metadata
- validation rules

Acceptance:

- transform test fixture converts dirty IBM i-like rows into expected SQL values
- invalid date/flag behavior follows policy

## Phase 4 — Relationship and access-path metadata

Deliverables:

- overlay DTOs
- key/ref/index validators
- Calcite `Statistic` mapping
- `RelCollation` mapping for LF/IX keys

Acceptance:

- unique key appears in `Statistic.getKeys`
- FK appears in `Statistic.getReferentialConstraints`
- index order appears in `Statistic.getCollations`

## Phase 5 — Avatica metadata

Deliverables:

- `JetAvaticaMeta`
- metadata result builders
- metadata pattern matching
- DBeaver compatibility tests

Acceptance:

- `DatabaseMetaData.getTables`, `getColumns`, `getPrimaryKeys`, `getImportedKeys`, `getExportedKeys`, `getIndexInfo` return expected rows
- DBeaver shows tables, columns, PK, FK, indexes

## Phase 6 — Sidecar lifecycle

Deliverables:

- server bootstrap
- context reload strategy
- connection invalidation or metadata versioning
- diagnostics endpoint

Acceptance:

- sidecar starts/stops cleanly
- metadata refresh behavior is deterministic
- failed metadata generation does not kill process

## Phase 7 — LF/IX physical access path spike

Deliverables:

- one PF fixture
- one simple LF/IX access path
- two equivalent queries
- performance/correctness comparison

Acceptance:

- query results match PF baseline
- logs show chosen access path
- planner/rule/cost path is documented

## Phase 8 — AFSQL seam tests

Deliverables:

- DTO-to-Flight metadata mapping tests
- `VirtualResultBatch` abstraction
- no production Flight SQL server

Acceptance:

- same PK/FK/index DTOs render to Avatica rows and hypothetical Flight SQL records
- query result batch can be row-oriented and column-oriented in tests
