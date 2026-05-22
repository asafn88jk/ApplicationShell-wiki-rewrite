---
id: package.ibmi-calcite-virtual-db.resource.text-expression-contract
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
dependsOn:
  - module.ibmi-calcite-workbench.resource.encoding-and-naming-policy
---

# Text Expression Contract

Text expression DTOs encode authored L1 expression policy. They do not describe metadata fetch behavior.

## Record Mapping Policy

`RecordMapping.textPolicy` requires:

- `trim: true`
- `ccsidCastEnabled: boolean`

When `ccsidCastEnabled` is `false`, generated text mappings use:

```sql
TRIM(source_field)
```

When `ccsidCastEnabled` is `true`, generated text mappings use:

```sql
TRIM(CAST(source_field AS VARCHAR(n) CCSID 424))
```

`n` is the source text column size from `L0Column.length`.

## Field Bidi Policy

`FieldMapping.bidiPolicy` is optional. Absence means no bidi conversion.

When present, it requires:

- `enabled: true`
- `sourceBidiStringType`
- `targetBidiStringType`

When a field bidi policy is created, the command applies these defaults before persistence:

- `sourceBidiStringType: ST6`
- `targetBidiStringType: ST6`

The source default reflects the practical driver assumption for source string type. The target default is only applied when the user explicitly enables bidi conversion for that field. Persisted field bidi policies always store concrete source and target string types.

## Bidi And CCSID Cast Interaction

Bidi conversion and CCSID casts are independent expression concerns. Per-field bidi conversion does not require `RecordMapping.textPolicy.ccsidCastEnabled: true`.

When `ccsidCastEnabled` is `false`, generated bidi mapping uses:

```sql
IBMI_BIDI_CONVERT(
  TRIM(source_field),
  sourceBidiStringType,
  targetBidiStringType
)
```

When `ccsidCastEnabled` is `true`, generated bidi mapping uses:

```sql
IBMI_BIDI_CONVERT(
  TRIM(CAST(source_field AS VARCHAR(n) CCSID 424)),
  sourceBidiStringType,
  targetBidiStringType
)
```

## Persistence Rule

Text expression DTOs must not store:

- raw sampled values
- decoded sampled values
- sample-derived conclusions
- metadata-fetch bidi settings
