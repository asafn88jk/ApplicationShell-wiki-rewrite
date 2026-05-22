---
id: resource-leumitdb-calcite-type-mapper
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/code/java/CalciteTypeMapper.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# CalciteTypeMapper Java Skeleton

## Purpose

Curate the mapping seam from SQL-visible metadata to Calcite type names.

## What to keep

- Switch first on JDBC type, then use SQL-visible type name fallback.
- Preserve length, precision, scale, and large-object flag.
- Map CLOB/DBCLOB/XML to string-compatible values with large-object marker.
- Map BLOB to binary-compatible value with large-object marker.

## What to drop

- Returning ANY silently without a diagnostic in production code.
- DDS-only source type mapping as public behavior.

## Adapted spec shape

```java
public CalciteColumnType map(String sqlTypeName, int jdbcType, Integer length, Integer precision, Integer scale) {
  // implementation chooses Calcite SqlTypeName plus nullable/large-object metadata
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
