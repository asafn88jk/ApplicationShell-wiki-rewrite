# 10 — Calcite and Jena Mapping

## Calcite role

Calcite should expose authored schemas over IBM i facts. It should not become the canonical source of IBM i metadata.

```text
L0 raw facts
  → generated raw Calcite schema
L1ProjectionDefinition
  → authored view/schema model
L2 materialized/query convenience
  → emitted view or materialization contract
```

## Namespace mapping

### Raw schema

```text
ibmi_raw.ARLIB__CUSTMAST
```

Columns preserve raw names or deterministic aliases:

```yaml
column:
  calciteName: BIRTHY
  source:
    systemLibrary: ARLIB
    systemFile: CUSTMAST
    systemField: BIRTHY
```

### Authored L1 schema

```text
business.Customer
```

L1 maps:

```yaml
projection:
  id: customer
  from:
    l0FileRef: ARLIB/CUSTMAST
  fields:
    - name: customer_id
      sourceField: CUSTNO
      semanticType: STRING
    - name: birth_date
      compose:
        year: BIRTHY
        month: BIRTHM
        day: BIRTHD
      semanticType: DATE
```

## Field unpacking vocabulary

| Term | Meaning |
|---|---|
| mapping | rename/retype/direct field mapping |
| transform | deterministic row-local operation |
| unpack | split packed/encoded/metatable field into multiple semantic fields |
| compose | combine multiple raw fields into one semantic field |
| aggregate | group/multi-row derivation |
| relationship overlay | authored or imported relationship metadata |
| materialization | persisted L2 artifact |

## Jena facts

Represent L0 as facts:

```turtle
:field_ARLIB_CUSTMAST_BIRTHY
  a ibmi:DdsField ;
  ibmi:systemLibrary "ARLIB" ;
  ibmi:systemFile "CUSTMAST" ;
  ibmi:systemField "BIRTHY" ;
  ibmi:ddsType "S" ;
  ibmi:length 4 ;
  ibmi:scale 0 .
```

Represent L1 semantics separately:

```turtle
:l1_customer_birth_date
  a jet:L1SemanticField ;
  jet:semanticType jet:Date ;
  jet:composes :field_ARLIB_CUSTMAST_BIRTHY,
               :field_ARLIB_CUSTMAST_BIRTHM,
               :field_ARLIB_CUSTMAST_BIRTHD .
```

## SHACL/Jena validation examples

Validate:
- every L0 field has system identity
- every L0 field has provenance
- every L1 field references existing L0 field(s) or declared expressions
- every L1 semantic date compose has year/month/day or an approved parser
- every emitted Calcite column has a reverse source reference
- relationship facts have declared evidence class
