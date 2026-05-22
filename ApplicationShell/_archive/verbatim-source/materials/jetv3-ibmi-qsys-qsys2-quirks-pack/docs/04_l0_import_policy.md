# 04 — JETv3 L0 Import Policy

## Canonical rule

`L0MetadataSnapshot` stores imported IBM i facts. It does not store desired semantic shape. It does not become L1. It does not normalize business meaning.

## Required identity fields

Every file-level fact must preserve:

```yaml
system:
  library: ARLIB
  file: CUSTMAST
  object_type: "*FILE"
  file_kind: PHYSICAL_FILE
sql:
  schema: ARLIB
  table: CUSTOMER_MASTER
  table_type: P
record:
  format_name: CUSTMASTR
member:
  member_name: "*FIRST"
```

Every field-level fact must preserve:

```yaml
field:
  ordinal: 17
  system_name: BIRTHY
  sql_name: BIRTH_YEAR
  dds_type: S
  dds_length: 4
  dds_scale: 0
  sql_type: NUMERIC
  jt400_converter: AS400ZonedDecimal
  ccsid: null
  nullable: false
```

## Provenance contract

```yaml
provenance:
  primary_source: QDBRTVFD
  supplemental_sources:
    - QSYS2.SYSCOLUMNS2
    - JT400.RecordFormat
  observed_at: "2026-05-15T00:00:00Z"
  connection_profile_id: "profile-prod-readonly"
  naming_mode: "system"
  libraries_property: "ARLIB,COMMONLIB"
  ibmi_release: "7.x"
  service_capabilities_ref: "service-snapshot-id"
```

## Reconciliation policy

| Conflict | Resolution |
|---|---|
| QDBRTVFD field type differs from `SYSCOLUMNS2` SQL type | Preserve both; mark SQL type as derived/supplementary |
| Long SQL name missing | Use system name as display fallback; keep `sql_name_source=fallback` |
| QSYS2 does not show a program-described or non-relational file | Keep object inventory fact; mark `sql_accessibility=unknown_or_not_sql_accessible` |
| DDS field has `ALIAS` | Store alias as SQL/long name candidate, not canonical system name |
| Multi-format LF | Store file-level LF and each record format separately |
| Join LF | Store join mapping/projection separately from base PF identities |
| Derived date/boolean detected | Store in `l1Proposal`, not L0 truth |

## L0 anti-patterns

Do not:

- rename fields during L0 import
- collapse PF and LF into a SQL view model only
- store generated L1 replica of every L0 field as default truth
- treat SQL constraints as the only relationship source
- treat LF keys as guaranteed foreign keys
- discard 10-character system names
- discard column text/headings/comments
- assume CCSID conversion is safe for Hebrew or mixed bidi data
