---
id: module.ibmi-calcite-workbench.resource.encoding-and-naming-policy
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
sourceMaterial:
  - materials/jetv3_ibmi_research_pack/05_hebrew_ccsid_bidi/hebrew_424_bidi_policy.md
  - materials/jetv3_ibmi_research_pack/10_test_fixtures/hebrew_decode_fixture.md
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
---

# Encoding And Naming Policy

IBM i text handling is an explicit L1/expression concern. L0 metadata records SQL-visible relation and column facts only and must not persist raw samples, decoded samples, inferred text conclusions, or hidden text conversion settings.

## L0 Text Metadata

For text columns, L0 stores SQL-visible type facts:

```json
{
  "name": "CUSTNAM",
  "sourceSqlTypeName": "CHAR",
  "jdbcType": 1,
  "calciteTypeName": "CHAR",
  "length": 40,
  "nullable": true
}
```

## CCSID Rules

- CCSID is fixed to 424 for this workbench unless a future user-approved spec changes that assumption.
- L0 does not store text conversion settings.
- L0 does not store bidi string type.
- L0 does not store raw bytes.
- L0 does not store decoded text.
- L0 does not store sample-derived conclusions.
- Sampling is an on-demand, single-field, ephemeral hint action. Its results are displayed to the user and discarded.

## L1 Text Expression Rules

Generated L1 text mappings always trim source text:

```sql
TRIM(source_field)
```

CCSID casts are emitted only when explicitly enabled at record level:

```sql
TRIM(CAST(source_field AS VARCHAR(n) CCSID 424))
```

`n` is the source field size. The cast is not the default because the cast changes the SQL expression and must be a deliberate record-level authoring decision.

Bidi conversion is never emitted by default. It is emitted only when a per-field L1 mapping mandates it:

```sql
IBMI_BIDI_CONVERT(
  TRIM(source_field),
  sourceBidiStringType,
  targetBidiStringType
)
```

If record-level CCSID cast is also enabled, the bidi function wraps the cast expression:

```sql
IBMI_BIDI_CONVERT(
  TRIM(CAST(source_field AS VARCHAR(n) CCSID 424)),
  sourceBidiStringType,
  targetBidiStringType
)
```

Bidi conversion does not require CCSID cast. When a field bidi policy is created, the command applies `BidiStringType.ST6` as the default source string type and default target string type before persistence. Persisted field bidi policies always store concrete source and target string types.

At minimum, potentially Hebrew text renders with `dir="auto"`.

## Naming Rules

System names and SQL names are separate facts:

| Form | Example | Use |
|---|---|---|
| System object name | `LIB/FILE` | Native object path, JT400, QSYS.LIB references |
| SQL qualified name | `LIB.FILE` | JDBC, QSYS2, Calcite namespace derivation |

IBM i object names may contain characters such as `#` and `@`. L0 preserves these names unchanged. L1 owns normalized/user-facing names and Calcite-safe aliases. When a Calcite-safe identifier differs from the source name, the mapping must keep a reverse source reference.
