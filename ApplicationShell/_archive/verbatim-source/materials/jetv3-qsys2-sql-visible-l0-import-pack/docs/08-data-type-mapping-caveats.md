# 08 — Data Type Mapping Caveats

## Decision

L0 uses SQL-visible type metadata as the public Calcite-facing model. DDS type codes stay out of the public DTO model.

## DB2-native SQL tables

DB2-native SQL tables are first-class base relations. They contain SQL-native data types that are not cleanly represented by DDS mappings:

- CLOB
- BLOB
- DBCLOB
- XML
- BOOLEAN
- DECFLOAT
- ROWID
- identity/generated columns

Source: IBM Db2 for i data type documentation: https://www.ibm.com/docs/en/i/7.6.0?topic=elements-data-types.

## DDS-to-SQL caveat

DDS fields exposed through SQL have SQL-visible types. IBM publishes DDS/SQL mappings. Source: IBM DDS/SQL mappings: https://www.ibm.com/support/pages/ddssql-data-type-mappings.

The importer uses SQL-visible type metadata from QSYS2.SYSCOLUMNS and JDBC metadata. Source: IBM SYSCOLUMNS documentation: https://www.ibm.com/docs/en/i/7.6.0?topic=views-syscolumns.

## DTO type fields

`L0Column` uses:

- `sourceSqlTypeName`
- `jdbcType`
- `calciteTypeName`
- `precision`
- `scale`
- `length`
- `nullable`
- `largeObject`

## Calcite type policy

Use JDBC metadata and Calcite type factories as the primary mapping path.

Required policy for SQL-native large or special types:

| SQL-visible type | DTO source type | Calcite-facing policy |
|---|---|---|
| CLOB | `CLOB` | map to character large/string-compatible type; mark `largeObject = true` |
| DBCLOB | `DBCLOB` | map to character large/string-compatible type; mark `largeObject = true` |
| BLOB | `BLOB` | map to binary large/varbinary-compatible type; mark `largeObject = true` |
| XML | `XML` | map to `VARCHAR` or `ANY` by configured policy; preserve `sourceSqlTypeName = XML` |
| DECFLOAT | `DECFLOAT` | map to decimal/double policy selected by implementation; preserve source type |
| BOOLEAN | `BOOLEAN` | map to Calcite boolean |
| ROWID | `ROWID` | map to binary/string/ANY policy selected by implementation; preserve source type |

The pack intentionally preserves `sourceSqlTypeName` so JETv3 can display DB2-native fidelity even when Calcite needs a practical row type.

## LOB UI and query implications

- Do not render full LOB values in table previews by default.
- Display length, nullness, and truncated preview.
- Do not assume LOB columns participate in ordinary key tuples.
- Trust catalog key metadata instead of type assumptions.
- Do not generate equality filters against LOB columns in default UI filters.
