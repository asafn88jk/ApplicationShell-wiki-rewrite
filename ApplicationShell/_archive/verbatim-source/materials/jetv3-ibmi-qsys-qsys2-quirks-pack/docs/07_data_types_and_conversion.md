# 07 — Data Types and Conversion

## Four-layer type model

JETv3 must keep these separate:

| Layer | Example | Owner |
|---|---|---|
| DDS type | `6P 2`, `8A`, `L`, `T`, `Z`, `4B 0` | L0 imported fact |
| SQL/Db2 type | `DECIMAL(6,2)`, `CHAR(8)`, `DATE` | QSYS2/JDBC supplement |
| JT400 converter | `AS400PackedDecimal`, `AS400Text`, `AS400Date` | adapter hint |
| L1 semantic shape | `Money`, `LocalDate`, `Boolean`, enum | authored projection |

## Common DDS mappings

| DDS | Typical SQL | Notes |
|---|---|---|
| `P` packed decimal | `DECIMAL(p,s)` | preserve scale exactly |
| `S` zoned decimal | `NUMERIC(p,s)` | common for display/numeric fields |
| `B` binary | `SMALLINT` / `INTEGER` / `BIGINT` | mapping depends on digits/bytes |
| `F` floating | `REAL` / `DOUBLE` / `FLOAT` | precision-sensitive |
| `A` character | `CHAR` / `VARCHAR` | CCSID required |
| `H` binary char | `CHAR FOR BIT DATA` / `VARCHAR FOR BIT DATA` | avoid text conversion |
| `G` graphic | `GRAPHIC` / `VARGRAPHIC` | CCSID-sensitive |
| `L` date | `DATE` | native date field, not numeric date |
| `T` time | `TIME` | native time field |
| `Z` timestamp | `TIMESTAMP` | native timestamp |

## Legacy semantic traps

### Integer dates

```text
20260515
150526
1260515
```

These are not dates at L0. They are numeric/char fields with possible L1 proposals:

```yaml
proposal:
  semantic_type: DATE
  parse_rule: YYYYMMDD
  confidence: sample_and_name_match
```

### Split date fields

```text
BIRTHY 4S 0
BIRTHM 2S 0
BIRTHD 2S 0
```

L1 can map:

```yaml
semantic_field: birth_date
compose:
  year: BIRTHY
  month: BIRTHM
  day: BIRTHD
target_type: DATE
```

### Booleans

Legacy flags are often:

```text
Y/N
1/0
A/I
blank/nonblank
```

L0 stores raw. L1 owns boolean mapping and accepted value set.

### Packed/zoned with implied decimals

Never infer scale from business name alone. Use DDS decimal positions.

### Nulls

DDS-era files often use sentinel values rather than SQL nulls. Preserve:
- declared nullability
- observed sentinels
- candidate L1 null rules

## Calcite mapping guidance

```yaml
ddsType: "6P 2"
sqlType: "DECIMAL(6,2)"
calciteType:
  typeName: DECIMAL
  precision: 6
  scale: 2
nullable: false
sourceValueSemantics: raw
```

L1 can emit:

```yaml
semanticType: MONEY
currencySource: "constant:ILS"
rawColumn: "AMOUNT"
```
