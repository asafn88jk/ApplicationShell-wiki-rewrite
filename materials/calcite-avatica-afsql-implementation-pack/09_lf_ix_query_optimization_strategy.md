# LF/IX Query Optimization Strategy

## Decision

Phase 1: implement metadata visibility, not physical access path selection.

```text
PF/L1 table correctness first
LF/IX metadata second
physical LF/IX access-path selection third, gated by spike
```

## Three distinct layers

| Layer | Question | Implementation |
|---|---|---|
| JDBC-visible metadata | What indexes/keys does the client see? | Avatica `getIndexInfo`, `getPrimaryKeys`, `getImportedKeys` |
| Planner-visible metadata | What does Calcite know for optimization? | `Statistic.getKeys`, `getCollations`, `getRowCount`, `getReferentialConstraints` |
| Execution access path | Which IBM i object/access path is used to fetch rows? | custom adapter, pushdown, rules, cost model |

## Representing LF/IX in Calcite metadata

| IBM i access path fact | Calcite representation |
|---|---|
| unique key | `Statistic.getKeys()` / `isKey()` |
| ordered key fields | `RelCollation` |
| descending/ascending key | `RelFieldCollation.Direction` |
| row count estimate | `Statistic.getRowCount()` |
| relation to PF | metadata only unless access path selection implemented |
| expression key | metadata; planner support deferred |
| select/omit | view predicate candidate; do not model as simple collation |
| join LF | projection/view candidate; not simple index |

## Access path DTO

```json
{
  "id": "idx.arlib.custmast.lf_by_status",
  "kind": "LOGICAL_FILE_ACCESS_PATH",
  "name": "CUSTSTAT",
  "baseTable": {
    "catalog": "JETCTX_SALES",
    "schema": "RAW_ARLIB",
    "table": "CUSTMAST"
  },
  "native": {
    "library": "ARLIB",
    "file": "CUSTSTAT",
    "objectKind": "LF"
  },
  "unique": false,
  "columns": [
    { "name": "STATUS", "ordinal": 1, "descending": false },
    { "name": "CUSTOMER_ID", "ordinal": 2, "descending": false }
  ],
  "selectOmit": null,
  "physicalSelectable": false,
  "provenance": "QSYS2.SYSKEYS"
}
```

## Avatica `getIndexInfo` mapping

| JDBC column | Value |
|---|---|
| `TABLE_CAT` | virtual catalog |
| `TABLE_SCHEM` | base table schema |
| `TABLE_NAME` | base table |
| `NON_UNIQUE` | `!unique` |
| `INDEX_QUALIFIER` | native library or null |
| `INDEX_NAME` | index/LF name |
| `TYPE` | tableIndexOther or tableIndexHashed/Clustered if known; use conservative value |
| `ORDINAL_POSITION` | key ordinal |
| `COLUMN_NAME` | column name |
| `ASC_OR_DESC` | `A` / `D` |
| `CARDINALITY` | estimate if known |
| `PAGES` | null unless known |
| `FILTER_CONDITION` | select/omit expression if safely representable |

## Physical LF/IX selection spike

Do not implement until these are proven:

1. Sidecar can choose PF vs LF/IX at row access time.
2. The LF/IX returns rows compatible with the requested projection.
3. Select/omit semantics are either faithfully enforced or excluded.
4. Calcite rules can choose the access path based on filters/order.
5. Cost model can prefer LF/IX without breaking correctness.
6. Tests show query equivalence between PF baseline and LF/IX-selected execution.

## Possible implementation paths after spike

| Path | Use |
|---|---|
| `ProjectableFilterableTable` with manual pushdown | simple predicates/projections; no custom planner convention |
| `TranslatableTable` + custom `RelNode` | advanced pushdown and cost model |
| custom `EnumerableRel` rules | convert logical table scan to custom enumerable access |
| materialized view/lattice ideas | not first-line for IBM i native access paths |
| SQL rewrite to LF table | dangerous unless LF shape is proven table-equivalent |

## Phase-1 acceptance criteria

- `getIndexInfo` returns LF/IX key metadata.
- Calcite `Statistic.getCollations` returns key order for applicable access paths.
- Unique LF/IX metadata contributes to `Statistic.getKeys` only when uniqueness is proven.
- Join/multiple-format/select-omit LF are not mislabeled as simple indexes.
- DBeaver can display indexes/keys without implying enforced DB2 constraints.
