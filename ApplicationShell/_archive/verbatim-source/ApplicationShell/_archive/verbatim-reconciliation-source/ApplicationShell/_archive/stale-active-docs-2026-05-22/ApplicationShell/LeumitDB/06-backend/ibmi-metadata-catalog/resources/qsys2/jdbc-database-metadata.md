---
id: resource-leumitdb-jdbc-database-metadata
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: jdbc-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: official-docs
sourcePath: https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/DatabaseMetaData.html
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JDBC DatabaseMetaData Fallback

## Purpose

Use `java.sql.DatabaseMetaData` as a driver-aware fallback when QSYS2 catalog views are missing release-specific columns or when a JT400 driver exposes more consistent table/column/index metadata.

## What to keep

- Use `getTables(null, schema, name, types)` to cross-check table/view existence.
- Use `getColumns(null, schema, table, "%")` to obtain JDBC type codes and type names for `CalciteTypeMapper`.
- Use `getIndexInfo(null, schema, table, false, false)` to cross-check index/key tuple evidence when QSYS2 index rows are incomplete.
- Use `getImportedKeys` only as a fallback cross-check for formal FK metadata; QSYS2 `SYSCST`/`SYSKEYCST`/`SYSREFCST` remains the primary persistence source.

## Adapted implementation shape

```java
DatabaseMetaData meta = connection.getMetaData();
try (ResultSet tables = meta.getTables(null, schema, name, new String[] {"TABLE", "VIEW"})) {
    // map TABLE_SCHEM, TABLE_NAME, TABLE_TYPE into fallback evidence only
}
try (ResultSet columns = meta.getColumns(null, schema, table, "%")) {
    // map DATA_TYPE, TYPE_NAME, COLUMN_SIZE, DECIMAL_DIGITS, NULLABLE
}
```

## Do not do

- Do not make JDBC fallback the owner of import semantics when QSYS2 has explicit evidence.
- Do not use driver metadata to invent source kinds (`DDS_PF`, `DDS_LF`, `DDS_JLF`, `DDS_IX`) that QSYS2 cannot support.
- Do not expose the `DatabaseMetaData` connection or credentials through diagnostics.
