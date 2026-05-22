---
id: resource-leumitdb-jetv3-dds-sql-type-mapper
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/generate/IbmiDdsSqlTypeMapper.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 DDS SQL Type Mapper

## Purpose

Curate the old mapper as a caution/reference for what not to expose as the main model.

## What to keep

- Some DDS-to-SQL mapping logic may remain useful as fallback or diagnostics.
- Type mapping must be centralized and tested.

## What to drop

- DDS fields as the main public metadata model.
- Assuming DDS-only objects cover SQL-native tables/views.

## Adapted spec shape

```text
Use SQL-visible metadata first.
Use DDS mapping only where QSYS2/JDBC evidence needs explanation or compatibility handling.
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
