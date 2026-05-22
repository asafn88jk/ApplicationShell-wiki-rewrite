---
id: resource-leumitdb-qsys2-syscolumns-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.5.0?topic=views-syscolumns
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/CalciteTypeMapper.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSCOLUMNS View

## Purpose

Use `QSYS2.SYSCOLUMNS` to import SQL-visible columns for base and derived L0 relations.

## What to keep

- Column order is `ordinal_position`.
- Public model stores SQL column names, source SQL type names, JDBC type fallback if available, length/precision/scale, nullable, hidden flag, system column name, and generated/expression caveats.
- SQL-native types such as LOB, XML, DECFLOAT, BOOLEAN, and ROWID must pass through the SQL-visible type mapper.

## Adapted query shape

```sql
select
    c.table_schema,
    c.table_name,
    c.column_name,
    c.system_column_name,
    c.ordinal_position,
    c.data_type,
    c.length,
    c.character_maximum_length,
    c.numeric_precision,
    c.numeric_scale,
    c.is_nullable,
    c.hidden,
    c.column_expression
from qsys2.syscolumns c
where c.table_schema = ?
  and c.table_name = ?
order by c.ordinal_position
```

Implementation may reduce the projection for older releases, but must keep enough fields to populate `l0_column` and type-mapping diagnostics.

## Do not do

- Do not import DDS-only field definitions as public column metadata.
- Do not silently map unknown types to `ANY`; create an `L0Diagnostic` when the mapper falls back.
