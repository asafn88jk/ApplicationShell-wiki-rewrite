---
id: resource-leumitdb-qsys2-sysindexes-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.4.0?topic=views-sysindexes
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0AccessPathCollector.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSINDEXES View

## Purpose

Use `QSYS2.SYSINDEXES` to discover SQL-created index/access-path providers and the base relation they belong to.

## What to keep

- For base relation import, list SQL indexes by `table_schema/table_name`.
- For direct index import, resolve by `index_schema/index_name`.
- Store index provider names, system names, base relation names, uniqueness, column count, sparse/filter flags, and encoded-vector indicators when exposed.
- Pair each row with ordered `SYSKEYS` rows before creating a usable `L0AccessPath`.

## Adapted query shapes

```sql
select
    i.index_schema,
    i.index_name,
    i.system_index_schema,
    i.system_index_name,
    i.table_schema,
    i.table_name,
    i.system_table_schema,
    i.system_table_name,
    i.is_unique,
    i.column_count,
    i.has_search_condition,
    i.is_encoded_vector_index
from qsys2.sysindexes i
where i.table_schema = ?
  and i.table_name = ?
```

```sql
select
    i.index_schema,
    i.index_name,
    i.table_schema,
    i.table_name,
    i.is_unique,
    i.column_count
from qsys2.sysindexes i
where i.index_schema = ?
  and i.index_name = ?
```

Implementation must probe optional columns (`has_search_condition`, encoded vector flags) per IBM i release.

## Access path use

- `IS_UNIQUE` maps to tuple-level uniqueness only.
- Sparse/filter and encoded-vector evidence should remain diagnostics/caveats until planner semantics are explicitly implemented.
- No `L0Relation` is created for the index itself.
