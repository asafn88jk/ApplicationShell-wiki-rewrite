---
id: resource-leumitdb-qsys2-discovery-snippets
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: schema-reference
curationMode: mapping
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view.md
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/Qsys2MetadataClient.java
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/Qsys2MetadataClientFixtureTest.java
implementationDeps: []
testingDeps: []
---

# QSYS2 Discovery Snippets

## Purpose

Define the discovery sequence and `Qsys2MetadataClient` method contract for metadata import/refresh. This adapts the JETv3 material into LeumitDB backend boundaries; exact SQL must still be verified against the target IBM i release and JT400 driver.

Leaf reference files each carry one primary source/ref. This compilation file links them and defines how implementation packets should combine them.

## Inputs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata]]

## Discovery order

```text
resolveTarget(SqlName)
  1. QSYS2.SYSFILES: broad file/object evidence and system names
  2. QSYS2.SYSTABLES: relation table/view fallback
  3. QSYS2.SYSINDEXES: direct index/access-path provider fallback
  4. JDBC DatabaseMetaData: driver fallback and type-code cross-check
```

For each relation branch:

```text
BASE_RELATION
  -> SYSCOLUMNS
  -> SYSCST + SYSKEYCST + SYSREFCST
  -> SYSINDEXES + SYSKEYS
  -> optional JDBC getIndexInfo fallback

DERIVED_RELATION
  -> SYSCOLUMNS
  -> SYSVIEWDEP for SQL views where available
  -> SYSFILES based-on evidence for DDS LF/JLF where available
  -> recursive imports for dependencies with visited guard

ACCESS_PATH_PROVIDER
  -> SYSINDEXES by index schema/name or SYSFILES index-like evidence
  -> resolve base relation
  -> SYSKEYS/JDBC key evidence
  -> recursive base import
```

## Target Java interface

```java
package com.leumitdb.catalog.l0;

public interface Qsys2MetadataClient {
    Optional<ResolvedSqlObject> resolveTarget(Connection connection, SqlName sqlName) throws SQLException;
    List<ColumnRow> loadColumns(Connection connection, SqlName relationName) throws SQLException;
    List<IndexRow> loadSqlIndexesForBase(Connection connection, SqlName baseRelationName) throws SQLException;
    Optional<IndexRow> loadSqlIndexByName(Connection connection, SqlName indexName) throws SQLException;
    List<KeyRow> loadIndexKeys(Connection connection, SqlName indexName) throws SQLException;
    List<ConstraintRow> loadConstraintHeaders(Connection connection, SqlName relationName) throws SQLException;
    List<ConstraintKeyRow> loadConstraintKeys(Connection connection, SqlName relationName) throws SQLException;
    Optional<RefConstraintRow> loadReferentialConstraint(Connection connection, SqlName constraintName) throws SQLException;
    List<DependencyRow> loadViewDependencies(Connection connection, SqlName relationName) throws SQLException;
    JdbcFallbackEvidence jdbcFallback(Connection connection, SqlName sqlName) throws SQLException;
}
```

## Adapted query packets

### Resolve through `SYSFILES`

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

Capability rule: implement a narrow fallback query when release-specific columns are missing. Required minimum fields are SQL schema/name, system schema/name, native type, and SQL object type.

### Relation fallback through `SYSTABLES`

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

### Columns through `SYSCOLUMNS`

```sql
select
    c.table_schema,
    c.table_name,
    c.column_name,
    c.system_column_name,
    c.ordinal_position,
    c.data_type,
    c.length,
    c.character_maximum_length,
    c.numeric_precision,
    c.numeric_scale,
    c.is_nullable,
    c.hidden,
    c.column_expression
from qsys2.syscolumns c
where c.table_schema = ?
  and c.table_name = ?
order by c.ordinal_position
```

### SQL indexes/access paths

For base relation import:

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
    i.column_count
from qsys2.sysindexes i
where i.table_schema = ?
  and i.table_name = ?
```

For direct index import:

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
    i.column_count
from qsys2.sysindexes i
where i.index_schema = ?
  and i.index_name = ?
```

For key tuple:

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

### Formal constraints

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

```sql
select
    k.constraint_schema,
    k.constraint_name,
    k.table_schema,
    k.table_name,
    k.column_name,
    k.system_column_name,
    k.ordinal_position
from qsys2.syskeycst k
where k.table_schema = ?
  and k.table_name = ?
order by k.constraint_schema, k.constraint_name, k.ordinal_position
```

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

### View dependencies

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

If `SYSVIEWDEP` is unavailable, record `VIEW_DEPENDENCY_UNAVAILABLE` and keep the derived relation import.

## JDBC fallback packet

```java
DatabaseMetaData meta = connection.getMetaData();
meta.getTables(null, schema, name, new String[] {"TABLE", "VIEW"});
meta.getColumns(null, schema, table, "%");
meta.getIndexInfo(null, schema, table, false, false);
meta.getImportedKeys(null, schema, table);
```

Fallback evidence is only a fallback/cross-check. QSYS2 formal constraints remain primary for persisted constraints.

## Diagnostics

| Code | When to emit |
|---|---|
| `QSYS2_COLUMN_UNAVAILABLE` | Release lacks an optional column needed for richer diagnostics; import continues with narrow projection |
| `TARGET_NOT_FOUND` | No QSYS2/JDBC evidence for input SQL name |
| `TARGET_AMBIGUOUS` | Conflicting QSYS2/JDBC evidence cannot be safely resolved |
| `ACCESS_PATH_KEYS_MISSING` | Provider exists but ordered key tuple cannot be loaded |
| `DDS_IX_UNSUPPORTED` | DDS IX cannot be mapped to base + keys on this release |
| `VIEW_DEPENDENCY_UNAVAILABLE` | Derived relation imported but dependencies are unavailable |
| `FORMAL_CONSTRAINT_INCOMPLETE` | FK or key constraint row is missing required referenced/key rows |

## Do not do

- Do not embed connection profile lookup in SQL discovery code.
- Do not use discovery queries to mutate IBM i state.
- Do not create public fields named after DDS internals (`pf`, `lf`, `nativeType`, etc.). Keep source evidence internal/diagnostic.
