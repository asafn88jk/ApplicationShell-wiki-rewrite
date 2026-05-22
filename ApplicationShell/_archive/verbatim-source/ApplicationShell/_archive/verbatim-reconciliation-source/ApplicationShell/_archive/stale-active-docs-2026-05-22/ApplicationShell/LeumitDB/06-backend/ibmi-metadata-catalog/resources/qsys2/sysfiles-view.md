---
id: resource-leumitdb-qsys2-sysfiles-view
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: ibm-docs
sourcePath: https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# QSYS2.SYSFILES View

## Purpose

Use `QSYS2.SYSFILES` as the first resolver for `LIB.FILE` input names. It bridges IBM i object/file concepts to SQL names and provides system names useful for stable diagnostics.

## What to keep

- Resolve both SQL schema/name and system schema/name for the requested object.
- Read broad source shape: native physical/logical object, SQL object type when present, based-on file evidence, and access-path/keyed evidence when exposed by the target release.
- Use `SYSFILES` before fallback sources because it can identify DDS-origin files that still have SQL-visible names.

## Adapted query shape

```sql
select
    f.table_schema,
    f.table_name,
    f.system_table_schema,
    f.system_table_name,
    f.native_type,
    f.sql_object_type,
    f.file_type,
    f.number_based_on_files,
    f.based_on_files,
    f.access_path_keyed,
    f.number_key_fields
from qsys2.sysfiles f
where f.table_schema = ?
  and f.table_name = ?
```

Implementation must tolerate missing release-specific columns by using a capability probe at startup or by falling back to a narrower projection.

## Classification use

| Evidence | Candidate branch |
|---|---|
| physical native file and selectable columns | `BASE_RELATION` (`source_kind = DDS_PF`) |
| logical native file with one based-on file | `DERIVED_RELATION` (`source_kind = DDS_LF`) |
| logical native file with multiple based-on files | `DERIVED_RELATION` (`source_kind = DDS_JLF`) |
| SQL object type `INDEX` or index-like object with base/key evidence | `ACCESS_PATH_PROVIDER` |
| source files or unresolved object shapes | `NON_IMPORTABLE` diagnostic |

## Do not do

- Do not expose `native_type`, `file_type`, or DDS-only fields in public semantic DTOs.
- Do not create a standalone L0 relation for IX/index objects.
- Do not infer FK relationships from file names, based-on files, or key fields.
