# Field Transform / Unpack / Aggregate / Mapping Model

## Terms

| Term | Definition | Example |
|---|---|---|
| Field mapping | one source field to one output field, preserving semantics | DDS `CUSTNO` → SQL `CUSTOMER_ID` |
| Field transform | one source field to one output field with type/value conversion | `CHAR(1) Y/N` → `BOOLEAN` |
| Field compose | multiple source fields to one output field | `YEAR`,`MONTH`,`DAY` → `DATE` |
| Field unpack | one source field or field group to multiple output fields | packed code/group field → multiple semantic fields |
| Field aggregate | multiple child/detail rows or repeated segments to one output value | repeated subtables → count/sum JSON/array summary |
| Derived column | value computed from source fields | `FULL_NAME = FIRST || ' ' || LAST` |
| Source-reference column | hidden/debug lineage value | `_JET_SOURCE_FILE`, `_JET_RRN`, `_JET_MEMBER` |
| Original DDS type | native DDS field descriptor | packed decimal, zoned, char, date-like numeric |
| JT400 converter type | runtime Java conversion hint | `BigDecimal`, `String`, `Date`, byte array |
| SQL/Calcite type | SQL-visible type | `DECIMAL(9,2)`, `DATE`, `BOOLEAN` |
| Semantic L1 type | business/domain meaning | `Money`, `BirthDate`, `CustomerStatus` |

## Canonical field DTO sketch

```json
{
  "id": "field.customer.birth_date",
  "sqlName": "BIRTH_DATE",
  "displayName": "Birth Date",
  "visibility": "VISIBLE",
  "sourceLineage": [
    { "library": "ARLIB", "file": "CUSTMAST", "field": "BDYY" },
    { "library": "ARLIB", "file": "CUSTMAST", "field": "BDMM" },
    { "library": "ARLIB", "file": "CUSTMAST", "field": "BDDD" }
  ],
  "nativeTypes": [
    { "field": "BDYY", "ddsType": "ZONED", "precision": 4, "scale": 0 },
    { "field": "BDMM", "ddsType": "ZONED", "precision": 2, "scale": 0 },
    { "field": "BDDD", "ddsType": "ZONED", "precision": 2, "scale": 0 }
  ],
  "calciteType": { "type": "DATE", "nullable": true },
  "semanticType": "BirthDate",
  "expression": {
    "kind": "COMPOSE_DATE",
    "parts": { "year": "BDYY", "month": "BDMM", "day": "BDDD" },
    "invalidPolicy": "NULL"
  }
}
```

## Transform expression vocabulary

| Expression kind | Input cardinality | Output cardinality | Notes |
|---|---:|---:|---|
| `IDENTITY` | 1 | 1 | no conversion beyond low-level type |
| `CAST` | 1 | 1 | explicit SQL type cast |
| `PACKED_TO_DECIMAL` | 1 | 1 | packed/zoned numeric normalization |
| `CHAR_FLAG_TO_BOOLEAN` | 1 | 1 | e.g., `Y/N`, `1/0`, blank/null |
| `NUMERIC_FLAG_TO_BOOLEAN` | 1 | 1 | e.g., `0/1`, `1/2` |
| `YYYYMMDD_TO_DATE` | 1 | 1 | integer/char date |
| `SPLIT_YMD_TO_DATE` | 3 | 1 | separate fields |
| `CODE_TO_ENUM` | 1 | 1 | code table/static map |
| `SUBSTRING` | 1 | 1 | extracting segment |
| `FIELD_GROUP_UNPACK` | 1/group | N | giant metatable/subtable |
| `ROW_AGGREGATE` | N rows | 1 | L2 only; requires grouping semantics |

## Examples

### Packed/zoned numeric to DECIMAL

```json
{
  "kind": "PACKED_TO_DECIMAL",
  "source": "BALAMT",
  "sourceDds": { "type": "PACKED", "precision": 11, "scale": 2 },
  "targetSql": { "type": "DECIMAL", "precision": 11, "scale": 2 },
  "invalidPolicy": "ERROR"
}
```

### CHAR flag to BOOLEAN

```json
{
  "kind": "CHAR_FLAG_TO_BOOLEAN",
  "source": "ACTIVE",
  "trueValues": ["Y", "1", "T"],
  "falseValues": ["N", "0", "F", ""],
  "unknownValues": ["?", " "],
  "targetSql": { "type": "BOOLEAN" },
  "invalidPolicy": "NULL"
}
```

### Numeric date to DATE

```json
{
  "kind": "YYYYMMDD_TO_DATE",
  "source": "BIRTHDT",
  "sourceSql": { "type": "INTEGER" },
  "targetSql": { "type": "DATE" },
  "min": "1900-01-01",
  "max": "2099-12-31",
  "zeroPolicy": "NULL",
  "invalidPolicy": "NULL"
}
```

### Split fields to DATE

```json
{
  "kind": "SPLIT_YMD_TO_DATE",
  "year": "BDYEAR",
  "month": "BDMONTH",
  "day": "BDDAY",
  "targetSql": { "type": "DATE" },
  "zeroPolicy": "NULL",
  "invalidPolicy": "NULL"
}
```

### Code to semantic enum

```json
{
  "kind": "CODE_TO_ENUM",
  "source": "STAT",
  "targetSql": { "type": "VARCHAR", "precision": 32 },
  "semanticType": "CustomerStatus",
  "map": {
    "A": "ACTIVE",
    "I": "INACTIVE",
    "H": "HOLD"
  },
  "unmappedPolicy": "RAW_CODE"
}
```

### Hebrew / CCSID-sensitive text

```json
{
  "kind": "IDENTITY",
  "source": "NAMEHEB",
  "native": { "ddsType": "CHAR", "length": 40, "ccsid": 424 },
  "targetSql": { "type": "VARCHAR", "precision": 40 },
  "semanticType": "LocalizedText",
  "metadata": {
    "sourceCcsid": 424,
    "directionality": "RTL",
    "bidiPolicy": "PRESERVE_SOURCE_METADATA_AND_NORMALIZE_ON_RENDER"
  }
}
```

### Field group unpack

```json
{
  "kind": "FIELD_GROUP_UNPACK",
  "sourceGroup": "METATABLE_SEGMENT_03",
  "layout": [
    { "offset": 1, "length": 3, "target": "PRODUCT_CODE", "type": "CHAR" },
    { "offset": 4, "length": 8, "target": "START_DATE", "type": "YYYYMMDD_TO_DATE" },
    { "offset": 12, "length": 9, "target": "LIMIT_AMOUNT", "type": "PACKED_TO_DECIMAL", "scale": 2 }
  ]
}
```

## Runtime execution policy

| Phase | Implementation |
|---|---|
| low-level native conversion | JT400/native reader converts bytes to Java primitives where possible |
| L0 normalization | preserve original DDS and conversion metadata |
| L1 transform | apply semantic expressions row-by-row |
| Calcite row type | expose only L1 chosen SQL types |
| source lineage | available as metadata; hidden SQL columns only when enabled |

## Java transform runtime sketch

```java
public interface FieldExpression {
  Object evaluate(SourceRow row, EvaluationContext ctx);
  VirtualSqlType outputType();
  List<SourceFieldRef> sources();
}

public final class SplitYmdToDate implements FieldExpression {
  private final SourceFieldRef year;
  private final SourceFieldRef month;
  private final SourceFieldRef day;

  @Override
  public Object evaluate(SourceRow row, EvaluationContext ctx) {
    Integer y = row.getInt(year);
    Integer m = row.getInt(month);
    Integer d = row.getInt(day);
    if (y == null || m == null || d == null || y == 0 || m == 0 || d == 0) {
      return null;
    }
    try {
      return LocalDate.of(y, m, d);
    } catch (DateTimeException ex) {
      return ctx.invalidValuePolicy().handle(ex);
    }
  }

  @Override
  public VirtualSqlType outputType() {
    return VirtualSqlType.date(true);
  }
}
```

## Validation checklist

- Every visible field has exactly one SQL type.
- Every semantic field has source lineage or explicit constant/expression provenance.
- Every transform declares invalid/null policy.
- Date transforms declare zero handling.
- Boolean transforms declare accepted true/false/unknown values.
- CCSID-sensitive fields preserve CCSID metadata.
- Hidden source fields are disabled by default for client-facing schemas.
