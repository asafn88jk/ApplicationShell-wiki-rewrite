---
id: resource-leumitdb-qsys2-syskeys-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.4.0?topic=views-syskeys
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0AccessPathCollector.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSKEYS View

## Purpose

Use `QSYS2.SYSKEYS` to turn an index/access-path provider into an ordered key tuple.

## What to keep

- Order by `ordinal_position`.
- Preserve column name, system column name, ordering direction, and key expression.
- Mark expression keys as not usable for simple column-predicate prefixes unless an unambiguous column name is exposed.

## Adapted query shape

```sql
select
    k.index_schema,
    k.index_name,
    k.system_index_schema,
    k.system_index_name,
    k.ordinal_position,
    k.column_name,
    k.system_column_name,
    k.ordering,
    k.key_expression
from qsys2.syskeys k
where k.index_schema = ?
  and k.index_name = ?
order by k.ordinal_position
```

## Key tuple rules

- Tuple `(A,B,C)` has usable prefixes `(A)`, `(A,B)`, `(A,B,C)` only.
- Tuple uniqueness is not column uniqueness unless the tuple length is one.
- Missing or expression-only key parts keep the provider record but set `l0_access_path.usable = false` or add a diagnostic if no usable tuple remains.
