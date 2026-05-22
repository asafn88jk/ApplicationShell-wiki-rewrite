---
id: resource-leumitdb-qsys2-syscst-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/ssw_ibm_i_74/db2/rbafzcatsyscst.htm
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0ConstraintRepository.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSCST View

## Purpose

Use `QSYS2.SYSCST` as the authoritative source for formal SQL/Db2 constraint headers.

## What to keep

- Import primary key, unique, foreign key, and check constraint headers by table schema/name.
- Store constraint schema/name, relation, type, enforcement/status fields when exposed, and generation timestamp.
- Join to `SYSKEYCST` for ordered key columns and to `SYSREFCST` for FK target constraint metadata.

## Adapted query shape

```sql
select
    c.constraint_schema,
    c.constraint_name,
    c.table_schema,
    c.table_name,
    c.constraint_type,
    c.enforced
from qsys2.syscst c
where c.table_schema = ?
  and c.table_name = ?
```

## Do not do

- Do not infer constraints from DDS keys, access paths, index names, or same-name columns.
- Do not attach base-table constraints to SQL views as synthetic view constraints.
