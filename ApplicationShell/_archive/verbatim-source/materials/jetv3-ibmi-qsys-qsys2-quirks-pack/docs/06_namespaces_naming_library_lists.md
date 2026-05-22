# 06 — Namespaces, Naming and Library Lists

## Naming dimensions

IBM i database identity is multi-dimensional:

| Dimension | Example | Notes |
|---|---|---|
| Library/system schema | `ARLIB` | 10-character system identity matters |
| SQL schema | `AccountsReceivable` | Can be longer / SQL-style |
| System file name | `CUSTMAST` | Native object name |
| SQL table name | `CUSTOMER_MASTER` | May differ from system name |
| Record format name | `CUSTMASTR` | Critical for DDS/JT400 |
| System field name | `BIRTHY` | Native field identity |
| SQL/long column name | `BIRTH_YEAR` | May come from DDS ALIAS or SQL DDL |

## Identity rule

Use a stable composite key for L0 facts:

```text
systemLibrary + systemFile + recordFormat + systemField + ordinal
```

Use SQL names as aliases and emitted names.

## SQL naming vs system naming

| Mode | Qualifier style | Unqualified object resolution |
|---|---|---|
| SQL naming | `schema.table` | default schema; often user profile if not specified |
| System naming | `library/file` historically; dot may work in newer levels | job library list for unqualified objects |

## JDBC trap

The IBM Toolbox for Java JDBC `libraries` property and URL default schema interact differently depending on naming mode. A default SQL schema can prevent library-list search for unqualified SQL statements.

JETv3 connection profile must make these explicit:

```yaml
naming: system
libraries: "ARLIB,COMMONLIB"
default_schema: null
allow_unqualified_sql: false
```

## UI rule

Every workbench object header should display:

```text
ARLIB/CUSTMAST  ·  SQL: ARLIB.CUSTOMER_MASTER  ·  Format: CUSTMASTR
```

Every field table should include:

| Column | Required |
|---|---|
| Ordinal | yes |
| System field | yes |
| SQL/long name | yes |
| DDS type | yes |
| SQL type | yes |
| CCSID | yes for char/graphic |
| Provenance | yes |
| L1 semantic mapping | separate, not L0 |

## Calcite namespace rule

Do not expose raw IBM i naming directly as the only Calcite name. Use a reversible mapping:

```yaml
calcite:
  schema: "ARLIB"
  table: "CUSTOMER_MASTER"
sourceRef:
  systemLibrary: "ARLIB"
  systemFile: "CUSTMAST"
  recordFormat: "CUSTMASTR"
```

For duplicate long names or illegal SQL identifiers, generate deterministic aliases and retain source refs.

## Source columns

Source-ref columns can be useful for debugging generated views, but they are not L1 semantics. Keep them as optional emitted artifact/debug metadata, not as L1 truth.
