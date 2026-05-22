# Spike Plan and Test Matrix

## Spike S1 — Calcite schema/statistic proof

Goal: prove programmatic Calcite schema can expose tables, row types, keys, references, and collations.

Fixture:

- `L1_CRM.CUSTOMER(CUSTOMER_ID, NAME, STATUS)`
- `L1_ORDERS.ORDER(ORDER_ID, CUSTOMER_ID, ORDER_DATE)`
- PK on customer/order
- FK order.customer_id → customer.customer_id
- index/order on order.customer_id

Pass:

- `SELECT` works
- `getRowType` matches expected types
- `Statistic.getKeys` has PK keys
- `Statistic.getReferentialConstraints` has FK
- `Statistic.getCollations` has order key

## Spike S2 — Avatica metadata proof

Goal: prove JDBC clients see overlay metadata.

Pass:

- `DatabaseMetaData.getTables` returns expected tables
- `getColumns` returns correct type/nullability/ordinal
- `getPrimaryKeys` returns PK rows
- `getImportedKeys` returns FK rows for child
- `getExportedKeys` returns FK rows for parent
- `getIndexInfo` returns LF/IX index rows
- DBeaver displays relationships

## Spike S3 — Field transform proof

Goal: prove dirty IBM i field shapes become semantic SQL columns.

Cases:

| Case | Input | Output |
|---|---|---|
| packed amount | packed/zoned numeric | `DECIMAL(11,2)` |
| char flag | `Y/N/blank` | `BOOLEAN/null` |
| numeric date | `20260515`, `0`, invalid | date/null/null or error by policy |
| split date | year/month/day | date |
| enum code | `A/I/H/X` | enum label/raw/null by policy |
| Hebrew text | CCSID metadata | `VARCHAR` plus metadata |
| subtable segment | encoded group | multiple output fields |

## Spike S4 — LF/IX metadata proof

Goal: classify access paths without lying.

Pass:

- simple LF key maps to index metadata and collation
- unique IX maps to key only if uniqueness proven
- join LF is not emitted as simple index
- select/omit LF records filter condition metadata but is not used for physical access by default

## Spike S5 — AFSQL seam proof

Goal: same DTOs render to Avatica and future Flight SQL metadata shapes.

Pass:

- primary key DTO renders to JDBC rows and Flight SQL primary-key records
- FK DTO renders to imported/exported/cross-reference shapes
- table/column DTOs contain enough fields for both protocols
- result batch abstraction can expose row and column views

## Test matrix

| Test id | Type | Target | Assertion |
|---|---|---|---|
| T001 | unit | identifier sanitizer | invalid IBM i names become deterministic SQL identifiers |
| T002 | unit | namespace mapper | `LIB.FILE` maps to `context.RAW_LIB.FILE` |
| T003 | unit | type mapper | DDS packed/zoned maps to expected DECIMAL |
| T004 | unit | date transforms | invalid/zero policy followed |
| T005 | unit | boolean transforms | true/false/unknown sets enforced |
| T006 | unit | CCSID metadata | CCSID preserved in column metadata |
| T007 | unit | overlay validator | FK source/target columns exist and type-compatible |
| T008 | unit | index classifier | LF/IX shape classification correct |
| T009 | unit | statistic provider | PK/UK bitsets generated from ordinal mapping |
| T010 | unit | collation provider | access-path order maps to `RelCollation` |
| T011 | integration | Calcite query | select/project/filter returns expected rows |
| T012 | integration | Calcite validation | unknown table/field rejected |
| T013 | integration | Avatica getTables | expected tables returned |
| T014 | integration | Avatica getColumns | expected column metadata returned |
| T015 | integration | Avatica getPrimaryKeys | composite key sequence correct |
| T016 | integration | Avatica getImportedKeys | child FK metadata correct |
| T017 | integration | Avatica getExportedKeys | parent FK metadata correct |
| T018 | integration | Avatica getIndexInfo | LF/IX index metadata correct |
| T019 | client | DBeaver | visible tables/columns/PK/FK/indexes |
| T020 | future seam | AFSQL DTO renderer | metadata DTOs render to Flight-compatible shape |
| T021 | regression | metadata refresh | stale connection behavior deterministic |
| T022 | regression | no false constraints | empty overlays produce empty key/FK metadata |
