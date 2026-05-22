---
id: resource-leumitdb-qsys2-syskeycst-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.4.0?topic=views-syskeycst
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0ConstraintRepository.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSKEYCST View

## Purpose

Use `QSYS2.SYSKEYCST` to collect ordered key columns for formal primary key, unique, and foreign key constraints.

## What to keep

- Order by constraint schema/name and `ordinal_position`.
- Store ordered local column names on `l0_constraint_key_part`.
- For foreign keys, resolve referenced columns by loading the referenced unique/primary constraint's `SYSKEYCST` rows and matching ordinal positions.

## Adapted query shape

```sql
select
    k.constraint_schema,
    k.constraint_name,
    k.table_schema,
    k.table_name,
    k.column_name,
    k.system_column_name,
    k.ordinal_position
from qsys2.syskeycst k
where k.table_schema = ?
  and k.table_name = ?
order by k.constraint_schema, k.constraint_name, k.ordinal_position
```

## Do not do

- Do not use `SYSKEYCST` for DDS LF key tuples. It is for formal SQL/Db2 constraints.
- Do not use key-column order to imply relationship direction without `SYSREFCST` FK evidence.
