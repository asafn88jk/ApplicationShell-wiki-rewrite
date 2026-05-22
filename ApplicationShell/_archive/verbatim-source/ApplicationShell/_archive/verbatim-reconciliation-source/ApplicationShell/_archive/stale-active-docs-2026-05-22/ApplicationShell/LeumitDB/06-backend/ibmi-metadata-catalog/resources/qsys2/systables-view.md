---
id: resource-leumitdb-qsys2-systables-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.6.0?topic=views-systables
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSTABLES View

## Purpose

Use `QSYS2.SYSTABLES` as a relation cross-check and fallback when `SYSFILES` is not enough to decide whether an object is a table or view.

## What to keep

- Confirm SQL-visible relations by SQL schema/name.
- Preserve table/view classification evidence for diagnostics and refresh fingerprints.
- Use table type only to classify relation shape; do not model IBM i DDS details from it.

## Adapted query shape

```sql
select
    t.table_schema,
    t.table_name,
    t.system_table_schema,
    t.system_table_name,
    t.table_type
from qsys2.systables t
where t.table_schema = ?
  and t.table_name = ?
```

## Classification use

| Evidence | Candidate branch |
|---|---|
| SQL table-like `table_type` | `BASE_RELATION` (`source_kind = SQL_TABLE` unless `SYSFILES` says DDS PF) |
| SQL view-like `table_type` | `DERIVED_RELATION` (`source_kind = SQL_VIEW` unless `SYSFILES` says DDS LF/JLF) |
| no row | Continue with `SYSFILES`/JDBC fallback or emit `NOT_FOUND` |

## Do not do

- Do not use `SYSTABLES` to find access path key tuples.
- Do not convert table/view type codes directly to frontend labels without the `L0Relation` abstraction.
