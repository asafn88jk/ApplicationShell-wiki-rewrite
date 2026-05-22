---
id: resource-leumitdb-qsys2-sysrefcst-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.5.0?topic=views-sysrefcst
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0ConstraintRepository.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSREFCST View

## Purpose

Use `QSYS2.SYSREFCST` to complete formal foreign key metadata from a `SYSCST` foreign-key constraint.

## What to keep

- Resolve referenced unique/primary constraint schema/name.
- Preserve match option, update rule, delete rule, and null referenced-target conditions as diagnostics.
- Load referenced constraint key columns with `SYSKEYCST` to build ordered local-to-referenced column pairs.

## Adapted query shape

```sql
select
    r.constraint_schema,
    r.constraint_name,
    r.unique_constraint_schema,
    r.unique_constraint_name,
    r.match_option,
    r.update_rule,
    r.delete_rule,
    r.column_count
from qsys2.sysrefcst r
where r.constraint_schema = ?
  and r.constraint_name = ?
```

## Do not do

- Do not create FK constraints from access path providers.
- Do not synthesize a parent target if `unique_constraint_schema/name` is null; record a diagnostic.
