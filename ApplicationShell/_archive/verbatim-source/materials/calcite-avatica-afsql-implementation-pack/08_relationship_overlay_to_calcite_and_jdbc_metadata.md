# Relationship Overlay to Calcite and JDBC Metadata

## Decision

Relationship overlays must feed **all** consumers:

1. UI/graph/read-model relationship display.
2. Calcite planner metadata.
3. Avatica/JDBC `DatabaseMetaData`.
4. Future Arrow Flight SQL metadata commands.

Do not keep separate PK/FK definitions per protocol.

## Canonical overlay shape

```json
{
  "id": "rel.customer_order.customer_id",
  "kind": "FOREIGN_KEY",
  "name": "FK_ORDER_CUSTOMER",
  "source": {
    "catalog": "JETCTX_SALES",
    "schema": "L1_ORDERS",
    "table": "ORDER",
    "columns": ["CUSTOMER_ID"]
  },
  "target": {
    "catalog": "JETCTX_SALES",
    "schema": "L1_CRM",
    "table": "CUSTOMER",
    "columns": ["CUSTOMER_ID"]
  },
  "cardinality": {
    "source": "MANY",
    "target": "ONE",
    "mandatory": false
  },
  "enforced": false,
  "updateRule": "NO_ACTION",
  "deleteRule": "NO_ACTION",
  "deferrability": "NOT_DEFERRABLE",
  "provenance": {
    "kind": "USER_AUTHORED",
    "confidence": 1.0,
    "sourceRefs": []
  },
  "visibility": {
    "planner": true,
    "jdbc": true,
    "ui": true,
    "afsql": true
  }
}
```

## Primary/unique key overlay

```json
{
  "id": "key.customer.pk",
  "kind": "PRIMARY",
  "name": "PK_CUSTOMER",
  "table": {
    "catalog": "JETCTX_SALES",
    "schema": "L1_CRM",
    "table": "CUSTOMER"
  },
  "columns": ["CUSTOMER_ID"],
  "enforced": false,
  "provenance": { "kind": "USER_AUTHORED", "confidence": 1.0 },
  "visibility": { "planner": true, "jdbc": true, "ui": true, "afsql": true }
}
```

## Calcite planner mapping

| Overlay | Calcite API |
|---|---|
| PK/UK | `Statistic.getKeys()` and `Statistic.isKey(ImmutableBitSet)` |
| FK | `Statistic.getReferentialConstraints()` |
| ordered FK/index columns | optional `RelCollation` when an access path exists |
| row count | `Statistic.getRowCount()` |
| unknown | return empty list/null, not invented metadata |

### Referential constraint sketch

Calcite `RelReferentialConstraintImpl` signatures vary by version. Verify exact constructor/static factory against the selected Calcite dependency.

```java
public final class JetReferentialConstraints {
  public static List<RelReferentialConstraint> toCalcite(
      VirtualTableMetadata table,
      List<VirtualReferenceMetadata> refs) {

    List<RelReferentialConstraint> out = new ArrayList<>();

    for (VirtualReferenceMetadata r : refs) {
      if (!r.visibility().planner()) continue;

      List<String> sourceQualifiedName = List.of(
          r.source().catalog(), r.source().schema(), r.source().table());
      List<String> targetQualifiedName = List.of(
          r.target().catalog(), r.target().schema(), r.target().table());

      List<IntPair> pairs = IntStream.range(0, r.columnPairs().size())
          .mapToObj(i -> IntPair.of(
              table.columnOrdinal(r.columnPairs().get(i).sourceColumn()),
              r.targetColumnOrdinals().get(i)))
          .toList();

      out.add(RelReferentialConstraintImpl.of(
          sourceQualifiedName,
          targetQualifiedName,
          pairs));
    }

    return List.copyOf(out);
  }
}
```

## Avatica/JDBC metadata rows

### `getPrimaryKeys`

Columns follow JDBC `DatabaseMetaData.getPrimaryKeys` shape:

| Column | Value |
|---|---|
| `TABLE_CAT` | virtual catalog |
| `TABLE_SCHEM` | schema |
| `TABLE_NAME` | table |
| `COLUMN_NAME` | key column |
| `KEY_SEQ` | 1-based ordinal |
| `PK_NAME` | overlay key name |

### `getImportedKeys`

For a child/foreign table:

| Column | Value |
|---|---|
| `PKTABLE_CAT` | target catalog |
| `PKTABLE_SCHEM` | target schema |
| `PKTABLE_NAME` | target table |
| `PKCOLUMN_NAME` | target column |
| `FKTABLE_CAT` | source catalog |
| `FKTABLE_SCHEM` | source schema |
| `FKTABLE_NAME` | source table |
| `FKCOLUMN_NAME` | source column |
| `KEY_SEQ` | 1-based ordinal |
| `UPDATE_RULE` | JDBC rule code |
| `DELETE_RULE` | JDBC rule code |
| `FK_NAME` | relationship name |
| `PK_NAME` | target key name |
| `DEFERRABILITY` | JDBC deferrability code |

### `getExportedKeys`

Same row shape as `getImportedKeys`, filtered by parent/target table.

### `getCrossReference`

Same row shape as `getImportedKeys`, filtered by both parent and foreign table.

## AFSQL mapping

| Overlay metadata | Flight SQL command |
|---|---|
| primary keys | `CommandGetPrimaryKeys` |
| imported keys | `CommandGetImportedKeys` |
| exported keys | `CommandGetExportedKeys` |
| cross references | `CommandGetCrossReference` |

## Metadata row builder sketch

```java
public final class JdbcKeyRows {
  public static List<Object[]> primaryKeyRows(List<VirtualKeyMetadata> keys) {
    List<Object[]> rows = new ArrayList<>();
    for (VirtualKeyMetadata key : keys) {
      if (!key.visibility().jdbc()) continue;
      short seq = 1;
      for (String column : key.columns()) {
        rows.add(new Object[] {
            key.table().catalog(),
            key.table().schema(),
            key.table().table(),
            column,
            seq++,
            key.name()
        });
      }
    }
    return rows;
  }
}
```

## Compatibility checklist

- Composite keys emit one row per column with stable `KEY_SEQ`.
- FK rows include both PK and FK table identities.
- Rule codes use JDBC constants, not strings.
- Metadata works even when relationships are not database-enforced.
- Overlay provenance is not exposed as JDBC standard columns; expose through JET system views if needed.
- DBeaver tests must inspect PK icon, FK relationship graph, and index list.
