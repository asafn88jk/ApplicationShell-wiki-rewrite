---
id: resource-leumitdb-qsys2-sysviewdep-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.5.0?topic=views-i-catalog-tables
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/L0DependencyRepository.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSVIEWDEP Catalog Entry

## Purpose

Use the catalog-documented `SYSVIEWDEP` entry as the preferred source for SQL view dependency targets when it is available on the target IBM i release.

## What to keep

- Query dependencies for derived relations classified as SQL views.
- Persist dependency edges from the view relation to referenced table/view names.
- Recursively import referenced table/view dependencies with the import visit guard.
- If the view dependency view is unavailable or incomplete, emit a diagnostic and allow JDBC/query-text fallback in a later implementation pass.

## Adapted query shape

```sql
select
    d.view_schema,
    d.view_name,
    d.object_schema,
    d.object_name,
    d.object_type
from qsys2.sysviewdep d
where d.view_schema = ?
  and d.view_name = ?
```

## Do not do

- Do not attach base-table foreign keys to the view.
- Do not fail the entire import solely because dependency evidence is unavailable; record an `L0Diagnostic`.
